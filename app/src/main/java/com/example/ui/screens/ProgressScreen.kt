package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AnalyticsRange
import com.example.domain.model.AppLanguage
import com.example.domain.util.DateUtil
import com.example.ui.components.ConsistencyBarChart
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.ExerciseProgressLineChart
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionCard
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.ProgressUiState
import com.example.ui.viewmodel.ProgressViewModel

@Composable
fun ProgressScreen(
  state: ProgressUiState,
  viewModel: ProgressViewModel
) {
  val strings = LocalStrings.current
  val lang = state.settings.language
  var showCustomRangeDialog by remember { mutableStateOf(false) }

  // Recovery Check-in state
  val existingToday = state.todayCheckIn
  var sleep by remember(existingToday?.id) { mutableIntStateOf(existingToday?.sleepQuality ?: 4) }
  var energy by remember(existingToday?.id) { mutableIntStateOf(existingToday?.energyLevel ?: 4) }
  var fatigue by remember(existingToday?.id) { mutableIntStateOf(existingToday?.generalFatigue ?: 2) }
  var recovery by remember(existingToday?.id) { mutableIntStateOf(existingToday?.recoveryFeeling ?: 4) }
  var hasPain by remember(existingToday?.id) { mutableStateOf(existingToday?.hasPainOrDiscomfort ?: false) }
  var painArea by remember(existingToday?.id) { mutableStateOf(existingToday?.discomfortArea ?: "") }
  var recoveryNotes by remember(existingToday?.id) { mutableStateOf(existingToday?.notes ?: "") }
  var savedFeedback by remember { mutableStateOf(false) }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item {
        Text(strings.navProgress, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
      }

      // Date Range Filter Chips
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          val ranges = listOf(
            AnalyticsRange.LAST_7_DAYS to (if (lang == AppLanguage.ARABIC) "٧ أيام" else "7 Days"),
            AnalyticsRange.LAST_30_DAYS to (if (lang == AppLanguage.ARABIC) "٣٠ يوماً" else "30 Days"),
            AnalyticsRange.LAST_90_DAYS to (if (lang == AppLanguage.ARABIC) "٩٠ يوماً" else "90 Days"),
            AnalyticsRange.LAST_6_MONTHS to (if (lang == AppLanguage.ARABIC) "٦ أشهر" else "6 Months"),
            AnalyticsRange.ALL_TIME to (if (lang == AppLanguage.ARABIC) "كل الوقت" else "All Time")
          )
          items(ranges) { (r, label) ->
            FilterChip(
              selected = state.range == r,
              onClick = { viewModel.setRange(r) },
              label = { Text(label) }
            )
          }
          item {
            FilterChip(
              selected = state.range == AnalyticsRange.CUSTOM,
              onClick = { showCustomRangeDialog = true },
              leadingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(16.dp)) },
              label = { Text(if (lang == AppLanguage.ARABIC) "مخصص" else "Custom") }
            )
          }
        }
      }

      // Consistency Metrics
      item {
        val c = state.consistency
        SectionCard {
          Text(strings.consistencySection, style = MaterialTheme.typography.titleMedium)
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill(strings.totalTrainingDays, c.totalCompletedDays.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            MetricPill(strings.completedThisWeek, c.trainingDaysThisWeek.toString(), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            MetricPill(strings.weeklyConsistency, "${c.weeklyConsistencyPercent}%", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricPill(strings.trainingDaysMonth, c.trainingDaysThisMonth.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            MetricPill(strings.monthlyConsistency, "${c.monthlyConsistencyPercent}%", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            MetricPill(strings.missedSessionsLabel, c.missedScheduledCount.toString(), MaterialTheme.colorScheme.error, Modifier.weight(1f))
          }
          Text(
            text = "${strings.restDaysLabel}: ${c.restDaysCount} • ${DateUtil.formatShortDate(state.customStartEpochDay, lang)} – ${DateUtil.formatShortDate(state.customEndEpochDay, lang)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          if (c.frequencyBuckets.isNotEmpty()) {
            ConsistencyBarChart(buckets = c.frequencyBuckets)
          }
        }
      }

      // Exercise Performance Analytics
      item {
        SectionCard {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(strings.exerciseAnalyticsSection, style = MaterialTheme.typography.titleMedium)
          }
          if (state.exerciseSummaries.isEmpty()) {
            EmptyStateBox(icon = Icons.Filled.AutoGraph, message = strings.noSessionsYet)
          } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(state.exerciseSummaries, key = { it.exerciseKey }) { summary ->
                val label = if (lang == AppLanguage.ARABIC) summary.exerciseNameAr else summary.exerciseNameEn
                FilterChip(
                  selected = state.selectedExerciseKey == summary.exerciseKey,
                  onClick = { viewModel.selectExercise(summary.exerciseKey) },
                  label = { Text(label) }
                )
              }
            }
            val selected = state.exerciseSummaries.firstOrNull { it.exerciseKey == state.selectedExerciseKey }
              ?: state.exerciseSummaries.first()

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              MetricPill(strings.totalRepsLabel, selected.totalHistoricalReps.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
              MetricPill(strings.setsCompletedLabel, selected.totalSetsCompleted.toString(), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
              val bestVal = selected.bestUnassistedRepsInSet?.let { "$it" }
                ?: selected.bestDurationInSetSec?.let { "${it}s" }
                ?: selected.bestAssistedRepsInSet?.let { "$it*" }
                ?: "-"
              MetricPill("Best Set", bestVal, MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
            }
            if (selected.bestAssistedRepsInSet != null && selected.bestUnassistedRepsInSet != null) {
              Text(
                text = if (lang == AppLanguage.ARABIC) {
                  "أفضل مجموعة بوزن الجسم: ${selected.bestUnassistedRepsInSet} | بمساعدة: ${selected.bestAssistedRepsInSet}"
                } else {
                  "Best standard set: ${selected.bestUnassistedRepsInSet} | Assisted set: ${selected.bestAssistedRepsInSet}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            val cmp = if (lang == AppLanguage.ARABIC) selected.latestComparisonTextAr else selected.latestComparisonTextEn
            cmp?.let {
              Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
            ExerciseProgressLineChart(points = selected.points)
          }
        }
      }

      // Rule-Based Progression Assistant
      item {
        SectionCard {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Text(strings.progressionAssistantTitle, style = MaterialTheme.typography.titleMedium)
          }
          Text(
            text = strings.progressionDisclaimer,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          if (state.progressionSuggestions.isEmpty()) {
            Text(
              text = strings.noSessionsYet,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          } else {
            state.progressionSuggestions.forEach { sug ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
              ) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text(
                    text = if (lang == AppLanguage.ARABIC) sug.exerciseNameAr else sug.exerciseNameEn,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Text(
                    text = if (lang == AppLanguage.ARABIC) sug.messageAr else sug.messageEn,
                    style = MaterialTheme.typography.bodySmall
                  )
                  Text(
                    text = if (lang == AppLanguage.ARABIC) sug.optionalReviewHintAr else sug.optionalReviewHintEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }
        }
      }

      // Daily Recovery & Readiness Check-in
      item {
        SectionCard {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.FavoriteBorder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(strings.recoverySectionTitle, style = MaterialTheme.typography.titleMedium)
          }

          ScaleSelectorRow(strings.sleepQuality, sleep) { sleep = it; savedFeedback = false }
          ScaleSelectorRow(strings.energyLevel, energy) { energy = it; savedFeedback = false }
          ScaleSelectorRow(strings.generalFatigue, fatigue) { fatigue = it; savedFeedback = false }
          ScaleSelectorRow(strings.recoveryFeeling, recovery) { recovery = it; savedFeedback = false }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = hasPain, onCheckedChange = { hasPain = it; savedFeedback = false })
            Text(strings.discomfortToggle, style = MaterialTheme.typography.bodyMedium)
          }

          if (hasPain) {
            OutlinedTextField(
              value = painArea,
              onValueChange = { painArea = it },
              label = { Text(strings.discomfortAreaLabel) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth()
            )
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
              ) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text(
                  text = strings.painSafetyWarning,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer
                )
              }
            }
          }

          OutlinedTextField(
            value = recoveryNotes,
            onValueChange = { recoveryNotes = it },
            label = { Text(strings.notes) },
            modifier = Modifier.fillMaxWidth()
          )

          Button(
            onClick = {
              viewModel.saveRecoveryCheckIn(sleep, energy, fatigue, recovery, hasPain, painArea, recoveryNotes)
              savedFeedback = true
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("recovery_save_btn")
          ) {
            Text(if (savedFeedback) "${strings.saveCheckIn} ✓" else strings.saveCheckIn)
          }

          // Historical Check-ins vs Training Sessions
          if (state.recoveryTrends.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            state.recoveryTrends.take(7).forEach { trend ->
              val ci = trend.checkIn
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = DateUtil.formatShortDate(ci.dateEpochDay, lang),
                      style = MaterialTheme.typography.labelLarge
                    )
                    if (trend.hadCompletedWorkout) {
                      Text(
                        text = trend.workoutNames.joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                      )
                    }
                    if (ci.hasPainOrDiscomfort && ci.discomfortArea.isNotBlank()) {
                      Text(
                        text = ci.discomfortArea,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                      )
                    }
                  }
                  Text(
                    text = "R:${ci.recoveryFeeling} E:${ci.energyLevel} S:${ci.sleepQuality}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.secondary
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showCustomRangeDialog) {
    var daysBack by remember { mutableIntStateOf(45) }
    AlertDialog(
      onDismissRequest = { showCustomRangeDialog = false },
      title = { Text(if (lang == AppLanguage.ARABIC) "نطاق مخصص" else "Custom Date Range") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val today = DateUtil.todayEpochDay()
          Text("${DateUtil.formatShortDate(today - daysBack, lang)} – ${DateUtil.formatShortDate(today, lang)}")
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { daysBack = (daysBack - 7).coerceAtLeast(1) }) { Text("-7d") }
            OutlinedButton(onClick = { daysBack += 7 }) { Text("+7d") }
            OutlinedButton(onClick = { daysBack += 30 }) { Text("+30d") }
          }
        }
      },
      confirmButton = {
        Button(onClick = {
          val today = DateUtil.todayEpochDay()
          viewModel.setCustomRange(today - daysBack, today)
          showCustomRangeDialog = false
        }) { Text(strings.confirm) }
      },
      dismissButton = { TextButton(onClick = { showCustomRangeDialog = false }) { Text(strings.cancel) } }
    )
  }
}

@Composable
private fun ScaleSelectorRow(
  label: String,
  value: Int,
  onSelected: (Int) -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text("$label ($value/5)", style = MaterialTheme.typography.bodyMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      (1..5).forEach { score ->
        FilterChip(
          selected = value == score,
          onClick = { onSelected(score) },
          label = { Text("$score") }
        )
      }
    }
  }
}
