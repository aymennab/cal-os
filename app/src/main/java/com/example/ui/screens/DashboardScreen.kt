package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.DayOverview
import com.example.domain.model.DayStatus
import com.example.domain.util.DateUtil
import com.example.ui.components.DayStatusChip
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionCard
import com.example.ui.components.colorForDayStatus
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.DashboardUiState

@Composable
fun DashboardScreen(
  state: DashboardUiState,
  onStartWorkout: (String) -> Unit,
  onResumeWorkout: (String) -> Unit,
  onOpenTrainingBuilder: () -> Unit,
  onOpenHistory: () -> Unit,
  onOpenRecovery: () -> Unit,
  onInspectSession: (String) -> Unit
) {
  val strings = LocalStrings.current
  val lang = state.settings.language

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Header Date & Active Program
      item {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = DateUtil.formatDate(state.todayEpochDay, lang),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = strings.navDashboard,
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold
            )
            state.activeProgram?.let { prog ->
              Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                  .clickable { onOpenTrainingBuilder() }
                  .testTag("dashboard_active_program_pill")
              ) {
                Text(
                  text = "${prog.name} • v${prog.currentVersionNumber}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
              }
            }
          }
        }
      }

      // Unfinished Session Recovery Card
      state.unfinishedSession?.let { activeSession ->
        item {
          SectionCard(
            borderColor = MaterialTheme.colorScheme.tertiary,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = strings.resumeWorkout,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                  text = "${activeSession.workoutName} • ${DateUtil.formatTimeOfDay(activeSession.startTimeMillis, lang)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Button(
                onClick = { onResumeWorkout(activeSession.id) },
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.tertiary,
                  contentColor = MaterialTheme.colorScheme.onTertiary
                ),
                modifier = Modifier.testTag("dashboard_resume_workout_btn")
              ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.size(4.dp))
                Text(strings.resumeTimer)
              }
            }
          }
        }
      }

      // Today's Hero Card
      item {
        val today = state.todayOverview
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_hero_rings),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.24f,
            modifier = Modifier.matchParentSize()
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.horizontalGradient(
                  listOf(
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                  )
                )
              )
          )
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = strings.todayActivityLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              if (today != null) {
                DayStatusChip(status = today.status)
              }
            }

            if (today != null && today.workoutTemplateId != null &&
              (today.status == DayStatus.PLANNED || today.status == DayStatus.RESCHEDULED)
            ) {
              Text(
                text = today.workoutName ?: strings.todayActivityLabel,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
              )
              if (today.rescheduledNote != null) {
                Text(
                  text = today.rescheduledNote,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.tertiary
                )
              }
              if (state.workoutExercisesPreview.isNotEmpty()) {
                Text(
                  text = state.workoutExercisesPreview.joinToString(" • "),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis
                )
              }
              Button(
                onClick = { onStartWorkout(today.workoutTemplateId) },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("dashboard_start_workout_btn")
              ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(strings.startWorkout, style = MaterialTheme.typography.titleSmall)
              }
            } else if (today?.status == DayStatus.COMPLETED) {
              Text(
                text = today.workoutName ?: strings.statusCompleted,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
              )
              OutlinedButton(
                onClick = {
                  today.completedSessionId?.let(onInspectSession) ?: onOpenHistory()
                },
                modifier = Modifier.testTag("dashboard_view_today_completed_btn")
              ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text(strings.quickHistory)
              }
            } else {
              Text(
                text = strings.restDayTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = if (today?.isOptionalDay == true) strings.optionalDaySubtitle else strings.restDaySubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                  onClick = onOpenTrainingBuilder,
                  modifier = Modifier.testTag("dashboard_open_schedule_btn")
                ) {
                  Icon(Icons.Filled.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.size(6.dp))
                  Text(strings.tabSchedule)
                }
                OutlinedButton(
                  onClick = onOpenRecovery,
                  modifier = Modifier.testTag("dashboard_open_recovery_btn")
                ) {
                  Icon(Icons.Filled.SelfImprovement, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.size(6.dp))
                  Text(strings.dailyRecoveryCheckIn)
                }
              }
            }
          }
        }
      }

      // 7-Day Weekly Overview
      item {
        SectionCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(strings.weeklyOverview, style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = onOpenTrainingBuilder) {
              Text(strings.tabSchedule)
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            state.weekOverviews.forEach { day ->
              WeekDayCell(
                overview = day,
                isToday = day.epochDay == state.todayEpochDay,
                lang = lang,
                modifier = Modifier
                  .weight(1f)
                  .clickable { onOpenTrainingBuilder() }
              )
            }
          }
        }
      }

      // Weekly Summary Metrics
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          MetricPill(
            label = strings.completedThisWeek,
            value = state.completedThisWeek.toString(),
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
          )
          MetricPill(
            label = strings.totalTrainingDays,
            value = state.totalCompletedDays.toString(),
            accent = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
          )
          MetricPill(
            label = strings.weeklyConsistency,
            value = "${state.weeklyConsistencyPercent}%",
            accent = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f)
          )
        }
      }

      // Upcoming Workout + Daily Recovery Quick Cards
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          SectionCard(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.upcomingWorkout,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val upcoming = state.upcomingWorkout
            if (upcoming != null) {
              Text(
                text = upcoming.workoutName ?: "-",
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = DateUtil.formatShortDate(upcoming.epochDay, lang),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
              )
            } else {
              Text(
                text = strings.statusRest,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          SectionCard(
            modifier = Modifier
              .weight(1f)
              .clickable { onOpenRecovery() }
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                Icons.Filled.FavoriteBorder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
              )
              Text(
                text = strings.dailyRecoveryCheckIn,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            val ci = state.todayCheckIn
            if (ci != null) {
              Text(
                text = "${ci.recoveryFeeling}/5",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.primary
              )
              Text(
                text = strings.statusCompleted,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            } else {
              Text(
                text = strings.add,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
              )
            }
          }
        }
      }

      // Recent Activity & Quick History Access
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(strings.recentActivity, style = MaterialTheme.typography.titleMedium)
          TextButton(
            onClick = onOpenHistory,
            modifier = Modifier.testTag("dashboard_quick_history_btn")
          ) {
            Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(4.dp))
            Text(strings.quickHistory)
          }
        }
      }

      if (state.recentSessions.isEmpty()) {
        item {
          SectionCard {
            EmptyStateBox(
              icon = Icons.Filled.FitnessCenter,
              message = strings.noRecentActivity
            )
          }
        }
      } else {
        items(state.recentSessions, key = { it.id }) { session ->
          SectionCard(
            modifier = Modifier
              .clickable { onInspectSession(session.id) }
              .testTag("dashboard_recent_session_${session.id}")
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = session.workoutName,
                  style = MaterialTheme.typography.titleSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "${DateUtil.formatShortDate(session.dateEpochDay, lang)} • ${session.programNameSnapshot} (v${session.programVersionNumber})",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              Text(
                text = DateUtil.formatDurationClock((session.elapsedPausedMillis / 1000L).toInt()),
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.primary
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun WeekDayCell(
  overview: DayOverview,
  isToday: Boolean,
  lang: com.example.domain.model.AppLanguage,
  modifier: Modifier = Modifier
) {
  val statusColor = colorForDayStatus(overview.status)
  val dateObj = DateUtil.fromEpochDay(overview.epochDay)
  val icon = when (overview.status) {
    DayStatus.COMPLETED -> Icons.Filled.CheckCircle
    DayStatus.PLANNED -> Icons.Filled.FitnessCenter
    DayStatus.REST -> Icons.Filled.Hotel
    DayStatus.MISSED -> Icons.Filled.RemoveCircleOutline
    DayStatus.RESCHEDULED -> Icons.Filled.EventRepeat
  }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = if (isToday) statusColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(
      width = if (isToday) 1.5.dp else 1.dp,
      color = if (isToday) statusColor else MaterialTheme.colorScheme.outlineVariant
    )
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Text(
        text = DateUtil.dayOfWeekName(overview.dayOfWeek, lang, short = true).take(3),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1
      )
      Text(
        text = dateObj.dayOfMonth.toString(),
        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
      )
      Box(
        modifier = Modifier
          .size(20.dp)
          .clip(CircleShape)
          .background(statusColor.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = statusColor,
          modifier = Modifier.size(13.dp)
        )
      }
    }
  }
}
