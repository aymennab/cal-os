package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.CustomEquipmentEntity
import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.AppLanguage
import com.example.domain.model.ExperienceLevel
import com.example.domain.util.DateUtil
import com.example.ui.components.SectionCard
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
  currentLanguage: AppLanguage,
  equipmentItems: List<CustomEquipmentEntity>,
  onLanguageChanged: (AppLanguage) -> Unit,
  onComplete: (
    language: AppLanguage,
    experience: ExperienceLevel,
    availableEquipmentIds: Set<String>,
    preferredDaysIso: Set<Int>,
    preferredHour: Int,
    preferredMinute: Int
  ) -> Unit,
  onSkip: () -> Unit
) {
  val strings = LocalStrings.current
  var selectedLang by remember(currentLanguage) { mutableStateOf(currentLanguage) }
  var experience by remember { mutableStateOf(ExperienceLevel.BEGINNER) }
  var selectedEquipment by remember(equipmentItems) {
    mutableStateOf(
      equipmentItems.filter { it.isAvailable }.map { it.id }.toSet()
        .ifEmpty { setOf("eq_none", "eq_pullup_bar") }
    )
  }
  var preferredDays by remember {
    mutableStateOf(
      setOf(
        AppDayOfWeek.SUNDAY.isoValue,
        AppDayOfWeek.TUESDAY.isoValue,
        AppDayOfWeek.THURSDAY.isoValue,
        AppDayOfWeek.FRIDAY.isoValue
      )
    )
  }
  var preferredHour by remember { mutableIntStateOf(14) }
  var preferredMinute by remember { mutableIntStateOf(0) }

  Scaffold { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Hero Banner
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(MaterialTheme.shapes.large)
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_hero_rings),
            contentDescription = strings.onboardingTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color.Black.copy(alpha = 0.2f), MaterialTheme.colorScheme.background.copy(alpha = 0.92f))
                )
              )
          )
          Column(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(
              text = strings.appName,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary
            )
            Text(
              text = strings.onboardingTitle,
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
              fontWeight = FontWeight.Bold
            )
          }
          TextButton(
            onClick = onSkip,
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(8.dp)
              .testTag("onboarding_skip_button")
          ) {
            Text(strings.skip)
          }
        }

        Text(
          text = strings.onboardingSubtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Language Choice
        SectionCard {
          Text(strings.chooseLanguage, style = MaterialTheme.typography.titleMedium)
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
              selected = selectedLang == AppLanguage.ARABIC,
              onClick = {
                selectedLang = AppLanguage.ARABIC
                onLanguageChanged(AppLanguage.ARABIC)
              },
              label = { Text("العربية (RTL)") },
              leadingIcon = if (selectedLang == AppLanguage.ARABIC) {
                { Icon(Icons.Filled.Check, contentDescription = null) }
              } else null,
              modifier = Modifier.testTag("onboarding_lang_ar")
            )
            FilterChip(
              selected = selectedLang == AppLanguage.ENGLISH,
              onClick = {
                selectedLang = AppLanguage.ENGLISH
                onLanguageChanged(AppLanguage.ENGLISH)
              },
              label = { Text("English (LTR)") },
              leadingIcon = if (selectedLang == AppLanguage.ENGLISH) {
                { Icon(Icons.Filled.Check, contentDescription = null) }
              } else null,
              modifier = Modifier.testTag("onboarding_lang_en")
            )
          }
        }

        // Training Experience
        SectionCard {
          Text(strings.trainingExperienceLabel, style = MaterialTheme.typography.titleMedium)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            ExperienceLevel.entries.forEach { lvl ->
              FilterChip(
                selected = experience == lvl,
                onClick = { experience = lvl },
                label = { Text(strings.experienceLabel(lvl, selectedLang)) }
              )
            }
          }
        }

        // Available Equipment
        SectionCard {
          Text(strings.selectEquipmentLabel, style = MaterialTheme.typography.titleMedium)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            equipmentItems.forEach { eq ->
              val isSelected = eq.id in selectedEquipment
              FilterChip(
                selected = isSelected,
                onClick = {
                  selectedEquipment = if (isSelected) selectedEquipment - eq.id else selectedEquipment + eq.id
                },
                label = {
                  Text(if (selectedLang == AppLanguage.ARABIC) eq.nameAr else eq.nameEn)
                }
              )
            }
          }
        }

        // Preferred Training Days & Reminder Time
        SectionCard {
          Text(strings.preferredDaysLabel, style = MaterialTheme.typography.titleMedium)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            val orderedDays = listOf(
              AppDayOfWeek.SUNDAY,
              AppDayOfWeek.MONDAY,
              AppDayOfWeek.TUESDAY,
              AppDayOfWeek.WEDNESDAY,
              AppDayOfWeek.THURSDAY,
              AppDayOfWeek.FRIDAY,
              AppDayOfWeek.SATURDAY
            )
            orderedDays.forEach { day ->
              val picked = day.isoValue in preferredDays
              FilterChip(
                selected = picked,
                onClick = {
                  preferredDays = if (picked && preferredDays.size > 1) {
                    preferredDays - day.isoValue
                  } else {
                    preferredDays + day.isoValue
                  }
                },
                label = { Text(DateUtil.dayOfWeekName(day, selectedLang, short = true)) }
              )
            }
          }

          Spacer(Modifier.height(4.dp))
          Text(strings.preferredTimeLabel, style = MaterialTheme.typography.titleSmall)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
              Text(
                text = DateUtil.formatHourMinute(preferredHour, preferredMinute),
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
              )
            }
            OutlinedButton(onClick = { preferredHour = (preferredHour + 23) % 24 }) {
              Text("-1h")
            }
            OutlinedButton(onClick = { preferredHour = (preferredHour + 1) % 24 }) {
              Text("+1h")
            }
          }
        }

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
        ) {
          Text(
            text = strings.initialProgramNotice,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(14.dp)
          )
        }

        Button(
          onClick = {
            onComplete(
              selectedLang,
              experience,
              selectedEquipment,
              preferredDays,
              preferredHour,
              preferredMinute
            )
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("onboarding_finish_button")
        ) {
          Text(strings.startUsingApp, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(16.dp))
      }
    }
  }
}
