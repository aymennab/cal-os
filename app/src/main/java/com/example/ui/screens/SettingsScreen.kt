package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.AppLanguage
import com.example.domain.model.LayoutDirectionMode
import com.example.domain.model.ThemeMode
import com.example.domain.util.DateUtil
import com.example.notifications.ReminderScheduler
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.SectionCard
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.SettingsUiState
import com.example.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  state: SettingsUiState,
  viewModel: SettingsViewModel
) {
  val strings = LocalStrings.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val settings = state.settings
  val lang = settings.language

  var hasNotifPerm by remember { mutableStateOf(ReminderScheduler.hasNotificationPermission(context)) }
  var showResetConfirm by remember { mutableStateOf(false) }
  var newCustomEq by remember { mutableStateOf("") }

  val permissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    hasNotifPerm = granted
    if (granted) ReminderScheduler.rescheduleAll(context, settings)
  }

  val exportLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.CreateDocument("application/json")
  ) { uri ->
    if (uri != null) {
      scope.launch {
        runCatching {
          val json = viewModel.buildBackupJson()
          context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
          }
        }.onSuccess {
          viewModel.notifyExportSuccess(
            if (lang == AppLanguage.ARABIC) "تم تصدير النسخة الاحتياطية بنجاح." else "Backup JSON exported successfully."
          )
        }
      }
    }
  }

  val importLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      scope.launch {
        runCatching {
          context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            ?: throw IllegalStateException("Unable to read file.")
        }.onSuccess { json ->
          viewModel.restoreBackupJson(json)
        }
      }
    }
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item {
        Text(strings.navSettings, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
      }

      // Status / Error / Restore Summary Banners
      state.statusMessage?.let { msg ->
        item {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.clickable { viewModel.clearMessages() }
          ) {
            Text(msg, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(14.dp))
          }
        }
      }
      state.errorMessage?.let { err ->
        item {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.clickable { viewModel.clearMessages() }
          ) {
            Text(err, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(14.dp))
          }
        }
      }
      state.restoreSummary?.let { sum ->
        item {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.clickable { viewModel.clearMessages() }
          ) {
            Text(
              text = if (lang == AppLanguage.ARABIC) {
                "تمت الاستعادة: ${sum.programsCount} برامج، ${sum.workoutsCountIfZero(sum.sessionsCount)} جلسات، ${sum.exercisesCount} تمرين."
              } else {
                "Restored: ${sum.programsCount} programs, ${sum.sessionsCount} sessions, ${sum.exercisesCount} exercises, ${sum.skillsCount} skills."
              },
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(14.dp)
            )
          }
        }
      }

      // Language, RTL/LTR & Theme
      item {
        SectionCard {
          Text(strings.appearanceAndLanguage, style = MaterialTheme.typography.titleMedium)

          Text(strings.languageLabel, style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = settings.language == AppLanguage.ARABIC,
              onClick = { viewModel.setLanguage(AppLanguage.ARABIC) },
              label = { Text("العربية") },
              modifier = Modifier.testTag("settings_lang_ar")
            )
            FilterChip(
              selected = settings.language == AppLanguage.ENGLISH,
              onClick = { viewModel.setLanguage(AppLanguage.ENGLISH) },
              label = { Text("English") },
              modifier = Modifier.testTag("settings_lang_en")
            )
          }

          Text(strings.layoutDirectionLabel, style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LayoutDirectionMode.entries.forEach { mode ->
              FilterChip(
                selected = settings.layoutDirectionMode == mode,
                onClick = { viewModel.setLayoutDirection(mode) },
                label = { Text(mode.name) }
              )
            }
          }

          Text(strings.themeLabel, style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
              FilterChip(
                selected = settings.themeMode == mode,
                onClick = { viewModel.setThemeMode(mode) },
                label = { Text(mode.name) }
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(strings.metricUnitsLabel, style = MaterialTheme.typography.bodyMedium)
            Switch(checked = settings.useMetricUnits, onCheckedChange = { viewModel.setMetricUnits(it) })
          }
        }
      }

      // Training Preferences
      item {
        SectionCard {
          Text(strings.trainingPreferences, style = MaterialTheme.typography.titleMedium)

          Text("${strings.defaultRestLabel}: ${settings.defaultRestSeconds}s", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(45, 60, 90, 120, 180).forEach { sec ->
              FilterChip(
                selected = settings.defaultRestSeconds == sec,
                onClick = { viewModel.setDefaultRestSeconds(sec) },
                label = { Text("${sec}s") }
              )
            }
          }

          Text(strings.weekStartDayLabel, style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(AppDayOfWeek.SUNDAY, AppDayOfWeek.MONDAY, AppDayOfWeek.SATURDAY).forEach { d ->
              FilterChip(
                selected = settings.weekStartDay == d,
                onClick = { viewModel.setWeekStartDay(d) },
                label = { Text(DateUtil.dayOfWeekName(d, lang, short = false)) }
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(strings.soundFeedbackLabel)
            Switch(checked = settings.soundEnabled, onCheckedChange = { viewModel.setSoundEnabled(it) })
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(strings.vibrationFeedbackLabel)
            Switch(checked = settings.vibrationEnabled, onCheckedChange = { viewModel.setVibrationEnabled(it) })
          }
        }
      }

      // Local Notifications & Weekday Schedule
      item {
        SectionCard {
          Text(strings.notificationsSection, style = MaterialTheme.typography.titleMedium)

          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
            OutlinedButton(
              onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(Icons.Filled.NotificationsActive, contentDescription = null)
              Spacer(Modifier.size(6.dp))
              Text(if (lang == AppLanguage.ARABIC) "منح إذن الإشعارات" else "Grant Notification Permission")
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(strings.enableReminders)
            Switch(
              checked = settings.remindersEnabled,
              onCheckedChange = { enabled ->
                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
                  permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                viewModel.setRemindersEnabled(enabled)
              }
            )
          }

          Text("${strings.preferredTimeLabel}: ${DateUtil.formatHourMinute(settings.preferredTrainingHour, settings.preferredTrainingMinute)}", style = MaterialTheme.typography.bodySmall)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
              viewModel.setDefaultReminderTime((settings.preferredTrainingHour + 23) % 24, settings.preferredTrainingMinute)
            }) { Text("-1h") }
            OutlinedButton(onClick = {
              viewModel.setDefaultReminderTime((settings.preferredTrainingHour + 1) % 24, settings.preferredTrainingMinute)
            }) { Text("+1h") }
            OutlinedButton(onClick = {
              viewModel.setDefaultReminderTime(settings.preferredTrainingHour, (settings.preferredTrainingMinute + 15) % 60)
            }) { Text("+15m") }
          }

          Text("${strings.preSessionReminderLabel}: ${settings.preSessionReminderMinutes} min", style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0, 15, 30, 60).forEach { min ->
              FilterChip(
                selected = settings.preSessionReminderMinutes == min,
                onClick = { viewModel.setPreSessionMinutes(min) },
                label = { Text("${min}m") }
              )
            }
          }

          // Per-weekday reminder configuration
          settings.weekdayReminders.forEach { cfg ->
            val day = AppDayOfWeek.fromIso(cfg.dayIso)
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Checkbox(
                    checked = cfg.enabled,
                    onCheckedChange = { viewModel.updateWeekdayReminder(cfg.dayIso, it, cfg.hour, cfg.minute) }
                  )
                  Text(DateUtil.dayOfWeekName(day, lang, short = false), style = MaterialTheme.typography.bodyMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = DateUtil.formatHourMinute(cfg.hour, cfg.minute),
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily)
                  )
                  TextButton(onClick = {
                    viewModel.updateWeekdayReminder(cfg.dayIso, cfg.enabled, (cfg.hour + 1) % 24, cfg.minute)
                  }) { Text("+1h") }
                }
              }
            }
          }

          OutlinedButton(
            onClick = {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              } else {
                viewModel.sendTestNotification()
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("settings_test_notification_btn")
          ) {
            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(strings.testNotification)
          }
        }
      }

      // Equipment Profile
      item {
        SectionCard {
          Text(strings.equipmentProfileTitle, style = MaterialTheme.typography.titleMedium)
          state.equipmentItems.forEach { eq ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Checkbox(checked = eq.isAvailable, onCheckedChange = { viewModel.toggleEquipment(eq.id, it) })
                Text(if (lang == AppLanguage.ARABIC) eq.nameAr else eq.nameEn)
              }
              if (!eq.isBuiltIn) {
                IconButton(onClick = { viewModel.deleteCustomEquipment(eq.id) }) {
                  Icon(Icons.Filled.Delete, contentDescription = strings.delete, modifier = Modifier.size(18.dp))
                }
              }
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
              value = newCustomEq,
              onValueChange = { newCustomEq = it },
              label = { Text(strings.addCustomEquipment) },
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
            Button(onClick = {
              if (newCustomEq.isNotBlank()) {
                viewModel.addCustomEquipment(newCustomEq, newCustomEq)
                newCustomEq = ""
              }
            }) { Text(strings.add) }
          }
        }
      }

      // Backup, Restore & Reset
      item {
        SectionCard {
          Text(strings.backupAndDataSection, style = MaterialTheme.typography.titleMedium)
          Button(
            onClick = { exportLauncher.launch("calisthenics_os_backup.json") },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("settings_export_backup_btn")
          ) {
            Icon(Icons.Filled.Backup, contentDescription = null)
            Spacer(Modifier.size(6.dp))
            Text(strings.exportBackup)
          }
          OutlinedButton(
            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("settings_import_backup_btn")
          ) {
            Icon(Icons.Filled.Restore, contentDescription = null)
            Spacer(Modifier.size(6.dp))
            Text(strings.importBackup)
          }
          OutlinedButton(
            onClick = { showResetConfirm = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("settings_reset_btn")
          ) {
            Icon(Icons.Filled.Delete, contentDescription = null)
            Spacer(Modifier.size(6.dp))
            Text(strings.resetProgramData)
          }
        }
      }
    }
  }

  if (showResetConfirm) {
    ConfirmActionDialog(
      title = strings.resetConfirmTitle,
      message = strings.resetConfirmMessage,
      confirmLabel = strings.reset,
      cancelLabel = strings.cancel,
      isDestructive = true,
      onConfirm = {
        viewModel.resetAllData(
          if (lang == AppLanguage.ARABIC) "تمت إعادة ضبط البيانات الافتراضية." else "Default training data restored."
        )
        showResetConfirm = false
      },
      onDismiss = { showResetConfirm = false }
    )
  }
}

private fun com.example.data.backup.BackupRestoreSummary.workoutsCountIfZero(n: Int): Int = n
