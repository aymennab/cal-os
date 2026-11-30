package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ExerciseEntity
import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.AppLanguage
import com.example.domain.model.ScheduleSlotType
import com.example.domain.util.DateUtil
import com.example.ui.components.DayStatusChip
import com.example.ui.components.SectionCard
import com.example.ui.components.colorForDayStatus
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.TrainingUiState
import com.example.ui.viewmodel.TrainingViewModel

@Composable
fun TrainingScheduleTab(
  state: TrainingUiState,
  viewModel: TrainingViewModel,
  onStartWorkout: (String) -> Unit
) {
  val strings = LocalStrings.current
  val lang = state.settings.language
  val detail = state.selectedProgramDetail ?: return

  var showRescheduleDialog by remember { mutableStateOf(false) }
  var showAddWorkoutToDateDialog by remember { mutableStateOf(false) }
  var showManualLogDialog by remember { mutableStateOf(false) }

  val workouts = detail.workouts.map { it.template }
  val workoutsById = workouts.associateBy { it.id }

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Monthly Calendar Card
    item {
      SectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = { viewModel.changeCalendarMonth(-1) }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = strings.back)
          }
          Text(
            text = DateUtil.formatMonthYear(state.calendarYear, state.calendarMonth, lang),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          IconButton(onClick = { viewModel.changeCalendarMonth(1) }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = strings.next)
          }
        }

        // Weekday headers aligned with weekStartDay
        val orderedWeekdays = (0..6).map { offset ->
          val iso = ((state.settings.weekStartDay.isoValue - 1 + offset) % 7) + 1
          AppDayOfWeek.fromIso(iso)
        }
        Row(modifier = Modifier.fillMaxWidth()) {
          orderedWeekdays.forEach { d ->
            Text(
              text = DateUtil.dayOfWeekName(d, lang, short = true).take(3),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f),
              textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
          }
        }

        // Grid cells
        val firstDay = state.monthDays.firstOrNull()
        val leadingEmpty = if (firstDay != null) {
          (firstDay.dayOfWeek.isoValue - state.settings.weekStartDay.isoValue + 7) % 7
        } else 0
        val cells: List<com.example.domain.model.DayOverview?> =
          List(leadingEmpty) { null } + state.monthDays
        val rows = cells.chunked(7)

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          rows.forEach { row ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              for (col in 0..6) {
                val cell = row.getOrNull(col)
                if (cell == null) {
                  Spacer(Modifier.weight(1f))
                } else {
                  val isSelected = cell.epochDay == state.selectedDateEpochDay
                  val statusColor = colorForDayStatus(cell.status)
                  val dayNum = DateUtil.fromEpochDay(cell.epochDay).dayOfMonth
                  Surface(
                    modifier = Modifier
                      .weight(1f)
                      .clickable { viewModel.selectDate(cell.epochDay) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                      width = if (isSelected) 1.5.dp else 1.dp,
                      color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                  ) {
                    Column(
                      modifier = Modifier.padding(vertical = 6.dp),
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                      Text(
                        text = dayNum.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily)
                      )
                      Box(
                        modifier = Modifier
                          .size(7.dp)
                          .clip(CircleShape)
                          .background(statusColor)
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    // Selected Date Inspector & One-Time Rescheduling Actions
    item {
      val selected = state.selectedDateOverview
      if (selected != null) {
        SectionCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = DateUtil.formatDate(selected.epochDay, lang),
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.weight(1f)
            )
            DayStatusChip(status = selected.status)
          }

          if (selected.workoutName != null) {
            Text(
              text = selected.workoutName,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary
            )
          }
          selected.rescheduledNote?.let { note ->
            Text(text = note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
          }

          if (state.selectedDateSessions.isNotEmpty()) {
            state.selectedDateSessions.forEach { sess ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { viewModel.inspectSession(sess.id) }
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(sess.workoutName, style = MaterialTheme.typography.titleSmall)
                  Text(
                    DateUtil.formatDurationClock((sess.elapsedPausedMillis / 1000L).toInt()),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily)
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            if (selected.workoutTemplateId != null) {
              Button(
                onClick = {
                  viewModel.startWorkoutOnDate(selected.workoutTemplateId, selected.epochDay, false, onStartWorkout)
                },
                modifier = Modifier.weight(1f)
              ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text(strings.startWorkout, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              OutlinedButton(
                onClick = { showRescheduleDialog = true },
                modifier = Modifier
                  .weight(1f)
                  .testTag("calendar_reschedule_btn")
              ) {
                Icon(Icons.Filled.EventRepeat, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text(strings.rescheduleAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            } else {
              OutlinedButton(
                onClick = { showAddWorkoutToDateDialog = true },
                modifier = Modifier.weight(1f)
              ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text(strings.addOneTimeWorkout, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = { viewModel.setDateRestOverride(detail.program.id, selected.epochDay) },
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Filled.Hotel, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.size(4.dp))
              Text(strings.markRestDay, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
              onClick = { showManualLogDialog = true },
              modifier = Modifier.weight(1f)
            ) {
              Text(strings.logUnscheduledWorkout, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }

          val hasException = detail.exceptions.any { it.dateEpochDay == selected.epochDay }
          if (hasException) {
            TextButton(onClick = { viewModel.clearDateException(detail.program.id, selected.epochDay) }) {
              Text(strings.clearException)
            }
          }
        }
      }
    }

    // Editable Weekly Schedule Template
    item {
      SectionCard {
        Text(strings.weeklyTemplateTitle, style = MaterialTheme.typography.titleMedium)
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
          val slot = detail.scheduleSlots.firstOrNull { it.dayOfWeekIso == day.isoValue }
          val slotType = slot?.let {
            runCatching { ScheduleSlotType.valueOf(it.slotType) }.getOrDefault(ScheduleSlotType.REST)
          } ?: ScheduleSlotType.REST
          val assignedName = when (slotType) {
            ScheduleSlotType.WORKOUT -> workoutsById[slot?.workoutTemplateId]?.name ?: strings.statusRest
            ScheduleSlotType.REST -> strings.statusRest
            ScheduleSlotType.OPTIONAL_REPLACEMENT -> strings.slotTypeLabel(ScheduleSlotType.OPTIONAL_REPLACEMENT, lang)
          }

          var expanded by remember { mutableStateOf(false) }
          Box {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .testTag("weekly_slot_${day.isoValue}")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(DateUtil.dayOfWeekName(day, lang, short = false), style = MaterialTheme.typography.titleSmall)
                Text(assignedName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
              }
            }

            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
              workouts.forEach { wt ->
                DropdownMenuItem(
                  text = { Text(wt.name) },
                  onClick = {
                    viewModel.updateWeeklySlot(detail.program.id, day, ScheduleSlotType.WORKOUT, wt.id)
                    expanded = false
                  }
                )
              }
              DropdownMenuItem(
                text = { Text(strings.slotTypeLabel(ScheduleSlotType.OPTIONAL_REPLACEMENT, lang)) },
                onClick = {
                  viewModel.updateWeeklySlot(detail.program.id, day, ScheduleSlotType.OPTIONAL_REPLACEMENT, null)
                  expanded = false
                }
              )
              DropdownMenuItem(
                text = { Text(strings.slotTypeLabel(ScheduleSlotType.REST, lang)) },
                onClick = {
                  viewModel.updateWeeklySlot(detail.program.id, day, ScheduleSlotType.REST, null)
                  expanded = false
                }
              )
            }
          }
        }
      }
    }
  }

  // Reschedule Selected Date's Workout to Another Date (e.g., +1 day)
  if (showRescheduleDialog && state.selectedDateOverview?.workoutTemplateId != null) {
    val srcDay = state.selectedDateOverview.epochDay
    val wtId = state.selectedDateOverview.workoutTemplateId
    var targetDay by remember { mutableStateOf(srcDay + 1) }

    AlertDialog(
      onDismissRequest = { showRescheduleDialog = false },
      title = { Text(strings.rescheduleAction) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("${DateUtil.formatDate(srcDay, lang)} -> ${DateUtil.formatDate(targetDay, lang)}")
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { targetDay -= 1 }) { Text("-1d") }
            OutlinedButton(onClick = { targetDay += 1 }) { Text("+1d") }
            OutlinedButton(onClick = { targetDay = DateUtil.todayEpochDay() }) { Text("Today") }
          }
        }
      },
      confirmButton = {
        Button(onClick = {
          viewModel.rescheduleDate(detail.program.id, srcDay, targetDay, wtId)
          viewModel.selectDate(targetDay)
          showRescheduleDialog = false
        }) { Text(strings.confirm) }
      },
      dismissButton = { TextButton(onClick = { showRescheduleDialog = false }) { Text(strings.cancel) } }
    )
  }

  // Schedule One-time Workout on Selected Date
  if (showAddWorkoutToDateDialog) {
    AlertDialog(
      onDismissRequest = { showAddWorkoutToDateDialog = false },
      title = { Text(strings.addOneTimeWorkout) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          workouts.forEach { wt ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  viewModel.scheduleOneTimeWorkout(detail.program.id, state.selectedDateEpochDay, wt.id)
                  showAddWorkoutToDateDialog = false
                }
            ) {
              Text(wt.name, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.titleSmall)
            }
          }
        }
      },
      confirmButton = { TextButton(onClick = { showAddWorkoutToDateDialog = false }) { Text(strings.close) } }
    )
  }

  // Log Manual Unscheduled Historical Workout
  if (showManualLogDialog) {
    ManualWorkoutLogDialog(
      exercises = state.allExercises,
      lang = lang,
      dateEpochDay = state.selectedDateEpochDay,
      onSave = { name, picked, notes ->
        viewModel.logManualUnscheduledWorkout(name, state.selectedDateEpochDay, picked, notes)
        showManualLogDialog = false
      },
      onDismiss = { showManualLogDialog = false }
    )
  }
}

@Composable
private fun ManualWorkoutLogDialog(
  exercises: List<ExerciseEntity>,
  lang: AppLanguage,
  dateEpochDay: Long,
  onSave: (String, List<Pair<ExerciseEntity, List<Int>>>, String) -> Unit,
  onDismiss: () -> Unit
) {
  val strings = LocalStrings.current
  var name by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var selectedExercise by remember { mutableStateOf(exercises.firstOrNull()) }
  var repsText by remember { mutableStateOf("10") }
  var setsText by remember { mutableStateOf("3") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("${strings.logUnscheduledWorkout} • ${DateUtil.formatShortDate(dateEpochDay, lang)}") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.programName) }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = setsText, onValueChange = { setsText = it.filter(Char::isDigit) }, label = { Text(strings.setsLabel) }, modifier = Modifier.weight(1f), singleLine = true)
          OutlinedTextField(value = repsText, onValueChange = { repsText = it.filter(Char::isDigit) }, label = { Text(strings.actualRepsLabel) }, modifier = Modifier.weight(1f), singleLine = true)
        }
        selectedExercise?.let { sel ->
          Text(
            text = if (lang == AppLanguage.ARABIC) sel.nameAr else sel.nameEn,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
          )
        }
        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(strings.notes) })
      }
    },
    confirmButton = {
      Button(onClick = {
        val ex = selectedExercise
        val s = setsText.toIntOrNull()?.coerceIn(1, 10) ?: 3
        val r = repsText.toIntOrNull()?.coerceIn(1, 200) ?: 10
        val list = if (ex != null) listOf(ex to List(s) { r }) else emptyList()
        onSave(name.ifBlank { "Unscheduled Session" }, list, notes)
      }) { Text(strings.save) }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
  )
}
