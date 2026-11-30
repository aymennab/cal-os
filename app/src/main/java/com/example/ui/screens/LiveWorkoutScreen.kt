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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.SetRecordEntity
import com.example.domain.model.AppLanguage
import com.example.domain.model.SessionExerciseStatus
import com.example.domain.model.SessionStatus
import com.example.domain.util.DateUtil
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionCard
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.LiveWorkoutUiState
import com.example.ui.viewmodel.LiveWorkoutViewModel
import com.example.ui.viewmodel.WorkoutCompletionSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveWorkoutScreen(
  state: LiveWorkoutUiState,
  viewModel: LiveWorkoutViewModel,
  onNavigateBack: () -> Unit
) {
  val strings = LocalStrings.current
  val lang = state.settings.language

  val summary = state.completionSummary
  if (summary != null) {
    SessionCompletionSummaryView(
      summary = summary,
      onDone = { viewModel.dismissSummary(onNavigateBack) }
    )
    return
  }

  val sessionFull = state.sessionFull
  if (sessionFull == null) {
    Scaffold(
      topBar = {
        TopAppBar(
          title = { Text(strings.liveSessionTitle) },
          navigationIcon = {
            IconButton(onClick = onNavigateBack) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
            }
          }
        )
      }
    ) { inner ->
      Box(Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
        Text(strings.liveSessionTitle)
      }
    }
    return
  }

  val session = sessionFull.session
  val exercises = sessionFull.exercises
  val currentItem = exercises.getOrNull(state.currentExerciseIndex)
  val isPaused = session.status == SessionStatus.PAUSED.name

  var showCancelConfirm by remember { mutableStateOf(false) }
  var showFinishDialog by remember { mutableStateOf(false) }
  var showReplacePicker by remember { mutableStateOf(false) }
  var showAddExercisePicker by remember { mutableStateOf(false) }
  var editingSet by remember { mutableStateOf<SetRecordEntity?>(null) }
  var sessionNotes by remember(session.id) { mutableStateOf(session.notes) }

  val completedCount = exercises.count { it.record.status == SessionExerciseStatus.COMPLETED.name }
  val totalCount = exercises.size.coerceAtLeast(1)
  val progress = completedCount.toFloat() / totalCount.toFloat()

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = session.workoutName,
              style = MaterialTheme.typography.titleMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "${strings.startedAt} ${DateUtil.formatTimeOfDay(session.startTimeMillis, lang)} • ${DateUtil.formatDurationClock(state.elapsedSessionSeconds)}",
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
              color = MaterialTheme.colorScheme.primary
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
          }
        },
        actions = {
          IconButton(
            onClick = { if (isPaused) viewModel.resumeSession() else viewModel.pauseSession() },
            modifier = Modifier.testTag("live_pause_resume_btn")
          ) {
            Icon(
              imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
              contentDescription = if (isPaused) strings.resumeSession else strings.pauseSession
            )
          }
          IconButton(
            onClick = { showCancelConfirm = true },
            modifier = Modifier.testTag("live_cancel_btn")
          ) {
            Icon(Icons.Filled.Close, contentDescription = strings.cancelSession, tint = MaterialTheme.colorScheme.error)
          }
        }
      )
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 600.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // Progress + Paused Banner
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LinearProgressIndicator(
              progress = { progress },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
            )
            if (isPaused) {
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.tertiaryContainer
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(strings.pauseSession, color = MaterialTheme.colorScheme.onTertiaryContainer)
                  TextButton(onClick = { viewModel.resumeSession() }) {
                    Text(strings.resumeSession)
                  }
                }
              }
            }
          }
        }

        // Exercise Switcher Chips
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(exercises) { idx, item ->
              val selected = idx == state.currentExerciseIndex
              val isDone = item.record.status == SessionExerciseStatus.COMPLETED.name
              val isSkipped = item.record.status == SessionExerciseStatus.SKIPPED.name
              val name = if (lang == AppLanguage.ARABIC) {
                item.record.exerciseNameArSnapshot.ifBlank { item.record.exerciseNameSnapshot }
              } else {
                item.record.exerciseNameSnapshot
              }
              FilterChip(
                selected = selected,
                onClick = { viewModel.selectExerciseIndex(idx) },
                label = {
                  Text(
                    text = "${idx + 1}. $name",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                },
                leadingIcon = if (isDone) {
                  { Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else if (isSkipped) {
                  { Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else null
              )
            }
            item {
              OutlinedButton(onClick = { showAddExercisePicker = true }) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text(strings.addExercise)
              }
            }
          }
        }

        // Rest Timer Card
        item {
          val timer = state.restTimer
          SectionCard(
            borderColor = if (timer.isRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.restTimerTitle, style = MaterialTheme.typography.titleSmall)
              }
              Text(
                text = DateUtil.formatDurationClock(timer.remainingSeconds),
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = if (timer.isRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedButton(onClick = { viewModel.adjustRestTimer(-15) }, modifier = Modifier.weight(1f)) {
                Text("-15s")
              }
              Button(
                onClick = {
                  if (timer.isRunning) viewModel.pauseRestTimer()
                  else if (timer.remainingSeconds > 0 && timer.remainingSeconds < timer.targetSeconds) viewModel.resumeRestTimer()
                  else viewModel.startRestTimer(currentItem?.record?.plannedRestSec ?: state.settings.defaultRestSeconds)
                },
                modifier = Modifier
                  .weight(1.4f)
                  .testTag("live_rest_toggle_btn")
              ) {
                Text(if (timer.isRunning) strings.pauseTimer else strings.resumeTimer)
              }
              OutlinedButton(
                onClick = {
                  viewModel.resetRestTimer(currentItem?.record?.plannedRestSec ?: state.settings.defaultRestSeconds)
                },
                modifier = Modifier.weight(1f)
              ) {
                Icon(Icons.Filled.Refresh, contentDescription = strings.resetTimer, modifier = Modifier.size(18.dp))
              }
              OutlinedButton(onClick = { viewModel.adjustRestTimer(15) }, modifier = Modifier.weight(1f)) {
                Text("+15s")
              }
            }
          }
        }

        // Current Exercise Logging Card
        if (currentItem != null) {
          item(key = currentItem.record.id) {
            val rec = currentItem.record
            val isDurationExercise = (rec.plannedDurationSec ?: 0) > 0
            val defaultInputVal = if (isDurationExercise) (rec.plannedDurationSec ?: 30) else rec.plannedRepsMax
            var actualInput by remember(rec.id, currentItem.sets.size) {
              mutableIntStateOf(defaultInputVal)
            }
            var isAssisted by remember(rec.id) { mutableStateOf(rec.isAssisted) }
            var assistanceNote by remember(rec.id) { mutableStateOf("") }
            var exNotes by remember(rec.id) { mutableStateOf(rec.notes) }
            var difficultyRating by remember(rec.id) { mutableStateOf(rec.difficultyRating) }

            val displayName = if (lang == AppLanguage.ARABIC) {
              rec.exerciseNameArSnapshot.ifBlank { rec.exerciseNameSnapshot }
            } else {
              rec.exerciseNameSnapshot
            }

            SectionCard {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                  )
                  val targetText = if (isDurationExercise) {
                    "${strings.targetLabel}: ${rec.plannedSets} × ${rec.plannedDurationSec}s"
                  } else {
                    "${strings.targetLabel}: ${rec.plannedSets} × ${rec.plannedRepsMin}–${rec.plannedRepsMax}"
                  }
                  Text(
                    text = targetText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                  )
                  currentItem.previousPerformanceText?.let { prev ->
                    Text(
                      text = "${strings.previousPerformance}: $prev",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.secondary
                    )
                  }
                  rec.replacedFromExerciseName?.let { oldName ->
                    Text(
                      text = "${strings.replaceExercise}: $oldName",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.tertiary
                    )
                  }
                }
                Row {
                  IconButton(onClick = { showReplacePicker = true }) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = strings.replaceExercise)
                  }
                  IconButton(
                    onClick = {
                      if (rec.status == SessionExerciseStatus.SKIPPED.name) {
                        viewModel.unskipExercise(rec.id)
                      } else {
                        viewModel.skipExercise(rec.id)
                      }
                    }
                  ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = strings.skipExercise)
                  }
                }
              }

              // Logged Sets List
              if (currentItem.sets.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  currentItem.sets.forEach { set ->
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = MaterialTheme.colorScheme.surfaceContainer,
                      modifier = Modifier
                        .fillMaxWidth()
                        .clickable { editingSet = set }
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        val valLabel = if ((set.actualDurationSec ?: 0) > 0) {
                          "${set.actualDurationSec}s"
                        } else {
                          "${set.actualReps} reps"
                        }
                        val assistTag = if (set.isAssisted) " (${strings.assistedLabel})" else ""
                        Text(
                          text = "#${set.setNumber} • $valLabel$assistTag",
                          style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily)
                        )
                        Row {
                          IconButton(onClick = { editingSet = set }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Edit, contentDescription = strings.edit, modifier = Modifier.size(16.dp))
                          }
                          IconButton(onClick = { viewModel.deleteLoggedSet(set.id) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Delete, contentDescription = strings.delete, modifier = Modifier.size(16.dp))
                          }
                        }
                      }
                    }
                  }
                }
              }

              // Set Input Stepper
              val nextSetNumber = currentItem.sets.size + 1
              Text(
                text = "${strings.currentSet}: $nextSetNumber / ${rec.plannedSets}",
                style = MaterialTheme.typography.titleSmall
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                OutlinedButton(onClick = { actualInput = (actualInput - 1).coerceAtLeast(0) }) {
                  Text("-1")
                }
                Surface(
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surfaceContainer,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                  Column(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Text(
                      text = actualInput.toString(),
                      style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFamily),
                      fontWeight = FontWeight.Bold
                    )
                    Text(
                      text = if (isDurationExercise) strings.actualSecondsLabel else strings.actualRepsLabel,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }
                OutlinedButton(onClick = { actualInput += 1 }) {
                  Text("+1")
                }
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
              ) {
                Checkbox(
                  checked = isAssisted,
                  onCheckedChange = {
                    isAssisted = it
                    viewModel.updateExerciseMeta(rec.id, difficultyRating, exNotes, it)
                  }
                )
                Text(strings.assistedLabel, style = MaterialTheme.typography.bodyMedium)
              }
              if (isAssisted) {
                OutlinedTextField(
                  value = assistanceNote,
                  onValueChange = { assistanceNote = it },
                  label = { Text(strings.notes) },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth()
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Button(
                  onClick = {
                    viewModel.logSet(
                      recordId = rec.id,
                      targetReps = if (isDurationExercise) (rec.plannedDurationSec ?: 30) else rec.plannedRepsMax,
                      actualReps = if (isDurationExercise) 0 else actualInput,
                      actualDurationSec = if (isDurationExercise) actualInput else null,
                      isAssisted = isAssisted,
                      assistanceNotes = assistanceNote,
                      autoSuggestRestSec = rec.plannedRestSec
                    )
                  },
                  modifier = Modifier
                    .weight(1.4f)
                    .height(48.dp)
                    .testTag("live_log_set_btn")
                ) {
                  Icon(Icons.Filled.Check, contentDescription = null)
                  Spacer(Modifier.size(6.dp))
                  Text(strings.logSetButton)
                }
                OutlinedButton(
                  onClick = {
                    viewModel.addExtraTargetSet(rec.id, rec.plannedSets, difficultyRating, exNotes, isAssisted)
                  },
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                ) {
                  Text(strings.addExtraSet, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
              }

              // Difficulty rating 1-5 & Exercise Notes
              Text(strings.difficultyRatingLabel, style = MaterialTheme.typography.labelMedium)
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..5).forEach { r ->
                  FilterChip(
                    selected = difficultyRating == r,
                    onClick = {
                      difficultyRating = r
                      viewModel.updateExerciseMeta(rec.id, r, exNotes, isAssisted)
                    },
                    label = { Text("$r") }
                  )
                }
              }

              OutlinedTextField(
                value = exNotes,
                onValueChange = {
                  exNotes = it
                  viewModel.updateExerciseMeta(rec.id, difficultyRating, it, isAssisted)
                },
                label = { Text(strings.notes) },
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
        }

        // Finish Session CTA
        item {
          Button(
            onClick = { showFinishDialog = true },
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("live_finish_workout_btn"),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary
            )
          ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text(strings.finishSession, style = MaterialTheme.typography.titleMedium)
          }
        }
      }
    }
  }

  if (showCancelConfirm) {
    ConfirmActionDialog(
      title = strings.cancelSessionConfirmTitle,
      message = strings.cancelSessionConfirmMsg,
      confirmLabel = strings.confirm,
      cancelLabel = strings.back,
      isDestructive = true,
      onConfirm = {
        showCancelConfirm = false
        viewModel.cancelSession(onNavigateBack)
      },
      onDismiss = { showCancelConfirm = false }
    )
  }

  if (showFinishDialog) {
    AlertDialog(
      onDismissRequest = { showFinishDialog = false },
      title = { Text(strings.finishSession) },
      text = {
        OutlinedTextField(
          value = sessionNotes,
          onValueChange = { sessionNotes = it },
          label = { Text("${strings.notes} (${strings.optional})") },
          modifier = Modifier.fillMaxWidth()
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showFinishDialog = false
            viewModel.finishSession(sessionNotes)
          },
          modifier = Modifier.testTag("live_confirm_finish_btn")
        ) {
          Text(strings.save)
        }
      },
      dismissButton = {
        TextButton(onClick = { showFinishDialog = false }) { Text(strings.cancel) }
      }
    )
  }

  if (showReplacePicker && currentItem != null) {
    ExerciseQuickPickerDialog(
      title = strings.replaceExercise,
      exercises = state.allExercises,
      lang = lang,
      onSelect = { ex ->
        viewModel.replaceExercise(currentItem.record.id, ex)
        showReplacePicker = false
      },
      onDismiss = { showReplacePicker = false }
    )
  }

  if (showAddExercisePicker) {
    ExerciseQuickPickerDialog(
      title = strings.addExercise,
      exercises = state.allExercises,
      lang = lang,
      onSelect = { ex ->
        viewModel.addExerciseToSession(ex)
        showAddExercisePicker = false
      },
      onDismiss = { showAddExercisePicker = false }
    )
  }

  editingSet?.let { setToEdit ->
    var repsText by remember(setToEdit.id) {
      mutableStateOf((setToEdit.actualDurationSec ?: setToEdit.actualReps).toString())
    }
    var assisted by remember(setToEdit.id) { mutableStateOf(setToEdit.isAssisted) }
    AlertDialog(
      onDismissRequest = { editingSet = null },
      title = { Text("${strings.edit} #${setToEdit.setNumber}") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = repsText,
            onValueChange = { repsText = it.filter { ch -> ch.isDigit() } },
            label = { Text(if (setToEdit.actualDurationSec != null) strings.actualSecondsLabel else strings.actualRepsLabel) },
            singleLine = true
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = assisted, onCheckedChange = { assisted = it })
            Text(strings.assistedLabel)
          }
        }
      },
      confirmButton = {
        Button(onClick = {
          val v = repsText.toIntOrNull() ?: 0
          val updated = if (setToEdit.actualDurationSec != null) {
            setToEdit.copy(actualDurationSec = v, isAssisted = assisted)
          } else {
            setToEdit.copy(actualReps = v, isAssisted = assisted)
          }
          viewModel.updateLoggedSet(updated)
          editingSet = null
        }) { Text(strings.save) }
      },
      dismissButton = {
        TextButton(onClick = { editingSet = null }) { Text(strings.cancel) }
      }
    )
  }
}

@Composable
private fun SessionCompletionSummaryView(
  summary: WorkoutCompletionSummary,
  onDone: () -> Unit
) {
  val strings = LocalStrings.current
  Scaffold { inner ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(inner)
        .padding(20.dp),
      contentAlignment = Alignment.Center
    ) {
      SectionCard(modifier = Modifier.widthIn(max = 520.dp)) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(48.dp)
        )
        Text(strings.sessionSummaryTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(summary.workoutName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          MetricPill(strings.durationLabel, DateUtil.formatDurationClock(summary.durationSeconds), modifier = Modifier.weight(1f))
          MetricPill(strings.exercisesCompletedLabel, summary.exercisesCompleted.toString(), modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          MetricPill(strings.setsCompletedLabel, summary.setsCompleted.toString(), modifier = Modifier.weight(1f))
          MetricPill(strings.totalRepsLabel, summary.totalReps.toString(), modifier = Modifier.weight(1f))
        }
        Text(
          text = "${strings.skippedExercisesLabel}: ${summary.skippedExercises}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (summary.notes.isNotBlank()) {
          Text("${strings.notes}: ${summary.notes}", style = MaterialTheme.typography.bodyMedium)
        }
        Button(
          onClick = onDone,
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("live_summary_done_btn")
        ) {
          Text(strings.done)
        }
      }
    }
  }
}

@Composable
fun ExerciseQuickPickerDialog(
  title: String,
  exercises: List<ExerciseEntity>,
  lang: AppLanguage,
  onSelect: (ExerciseEntity) -> Unit,
  onDismiss: () -> Unit
) {
  val strings = LocalStrings.current
  var query by remember { mutableStateOf("") }
  val filtered = remember(query, exercises) {
    val q = query.trim().lowercase()
    if (q.isBlank()) exercises
    else exercises.filter { it.nameEn.lowercase().contains(q) || it.nameAr.lowercase().contains(q) }
  }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = {
      Column(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          label = { Text(strings.search) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          items(filtered, key = { it.id }) { ex ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelect(ex) }
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text(
                  text = if (lang == AppLanguage.ARABIC) ex.nameAr else ex.nameEn,
                  style = MaterialTheme.typography.titleSmall
                )
                Text(
                  text = if (lang == AppLanguage.ARABIC) ex.nameEn else ex.nameAr,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(strings.close) }
    }
  )
}
