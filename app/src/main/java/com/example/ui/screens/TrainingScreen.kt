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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.ProgramVersionEntity
import com.example.data.local.entity.TrainingProgramEntity
import com.example.data.local.entity.WorkoutTemplateEntity
import com.example.data.local.entity.WorkoutTemplateExerciseEntity
import com.example.domain.model.AppLanguage
import com.example.domain.model.WorkoutSectionType
import com.example.domain.util.DateUtil
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.SectionCard
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.TrainingUiState
import com.example.ui.viewmodel.TrainingViewModel

@Composable
fun TrainingScreen(
  state: TrainingUiState,
  viewModel: TrainingViewModel,
  initialTabIndex: Int = 0,
  onStartWorkout: (String) -> Unit
) {
  val strings = LocalStrings.current
  var selectedTab by remember(initialTabIndex) { mutableIntStateOf(initialTabIndex) }

  val tabs = listOf(
    strings.tabPrograms,
    strings.tabSchedule,
    strings.tabWorkouts,
    strings.tabHistory
  )

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
    ) {
      ScrollableTabRow(
        selectedTabIndex = selectedTab,
        edgePadding = 16.dp
      ) {
        tabs.forEachIndexed { idx, title ->
          Tab(
            selected = selectedTab == idx,
            onClick = { selectedTab = idx },
            text = { Text(title) },
            modifier = Modifier.testTag("training_tab_$idx")
          )
        }
      }

      when (selectedTab) {
        0 -> ProgramsBuilderTab(state = state, viewModel = viewModel)
        1 -> TrainingScheduleTab(state = state, viewModel = viewModel, onStartWorkout = onStartWorkout)
        2 -> WorkoutsBuilderTab(state = state, viewModel = viewModel, onStartWorkout = onStartWorkout)
        else -> TrainingHistoryTab(state = state, viewModel = viewModel)
      }
    }
  }
}

@Composable
private fun ProgramsBuilderTab(
  state: TrainingUiState,
  viewModel: TrainingViewModel
) {
  val strings = LocalStrings.current
  val lang = state.settings.language
  var showCreateProgram by remember { mutableStateOf(false) }
  var editingProgram by remember { mutableStateOf<TrainingProgramEntity?>(null) }
  var showVersionsFor by remember { mutableStateOf<List<ProgramVersionEntity>?>(null) }

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(strings.tabPrograms, style = MaterialTheme.typography.titleLarge)
        Button(
          onClick = { showCreateProgram = true },
          modifier = Modifier.testTag("create_program_btn")
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.size(4.dp))
          Text(strings.createProgram)
        }
      }
    }

    items(state.programs, key = { it.id }) { prog ->
      val isSelected = state.selectedProgramDetail?.program?.id == prog.id
      SectionCard(
        borderColor = if (prog.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.clickable { viewModel.selectProgram(prog.id) }
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(prog.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              if (prog.isActive) {
                Surface(
                  shape = RoundedCornerShape(50),
                  color = MaterialTheme.colorScheme.primaryContainer
                ) {
                  Text(
                    text = strings.activeBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                  )
                }
              }
            }
            if (prog.description.isNotBlank()) {
              Text(prog.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
              text = "${prog.trainingFocus} • ${strings.versionPrefix} ${prog.currentVersionNumber} • ${DateUtil.formatShortDate(prog.startDateEpochDay, lang)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary
            )
          }
          IconButton(onClick = { editingProgram = prog }) {
            Icon(Icons.Filled.Edit, contentDescription = strings.edit)
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (!prog.isActive) {
            Button(onClick = { viewModel.activateProgram(prog.id) }) {
              Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.size(4.dp))
              Text(strings.activateProgram)
            }
          }
          if (isSelected) {
            OutlinedButton(
              onClick = { showVersionsFor = state.selectedProgramDetail?.versions.orEmpty() },
              modifier = Modifier.testTag("program_versions_btn")
            ) {
              Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.size(4.dp))
              Text("${strings.versionHistory} (${state.selectedProgramDetail?.versions?.size ?: 0})")
            }
          } else {
            OutlinedButton(onClick = { viewModel.selectProgram(prog.id) }) {
              Text(strings.tabWorkouts)
            }
          }
        }
      }
    }
  }

  if (showCreateProgram) {
    ProgramEditDialog(
      title = strings.createProgram,
      initialName = "",
      initialDesc = "",
      initialFocus = "",
      initialNotes = "",
      showActivateToggle = true,
      onConfirm = { name, desc, focus, notes, activate ->
        viewModel.createProgram(name, desc, focus, notes, activate)
        showCreateProgram = false
      },
      onDismiss = { showCreateProgram = false }
    )
  }

  editingProgram?.let { prog ->
    ProgramEditDialog(
      title = strings.edit,
      initialName = prog.name,
      initialDesc = prog.description,
      initialFocus = prog.trainingFocus,
      initialNotes = prog.notes,
      showActivateToggle = false,
      onConfirm = { name, desc, focus, notes, _ ->
        viewModel.updateProgramDetails(prog.id, name, desc, focus, notes)
        editingProgram = null
      },
      onDismiss = { editingProgram = null }
    )
  }

  showVersionsFor?.let { versions ->
    AlertDialog(
      onDismissRequest = { showVersionsFor = null },
      title = { Text(strings.versionHistory) },
      text = {
        LazyColumn(
          modifier = Modifier.height(300.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(versions, key = { it.id }) { v ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "${strings.versionPrefix} ${v.versionNumber} • ${DateUtil.formatTimeOfDay(v.createdAt, lang)}",
                  style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                  color = MaterialTheme.colorScheme.primary
                )
                Text(v.changeSummary, style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showVersionsFor = null }) { Text(strings.close) }
      }
    )
  }
}

@Composable
private fun WorkoutsBuilderTab(
  state: TrainingUiState,
  viewModel: TrainingViewModel,
  onStartWorkout: (String) -> Unit
) {
  val strings = LocalStrings.current
  val lang = state.settings.language
  val detail = state.selectedProgramDetail

  var showCreateWorkout by remember { mutableStateOf(false) }
  var renamingWorkout by remember { mutableStateOf<WorkoutTemplateEntity?>(null) }
  var deletingWorkout by remember { mutableStateOf<WorkoutTemplateEntity?>(null) }
  var addingExerciseToWorkoutId by remember { mutableStateOf<String?>(null) }
  var replacingTemplateExercise by remember { mutableStateOf<WorkoutTemplateExerciseEntity?>(null) }
  var editingTemplateExercise by remember { mutableStateOf<WorkoutTemplateExerciseEntity?>(null) }

  if (detail == null) return

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(detail.program.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text("${strings.versionPrefix} ${detail.program.currentVersionNumber}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
        Button(
          onClick = { showCreateWorkout = true },
          modifier = Modifier.testTag("create_workout_template_btn")
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.size(4.dp))
          Text(strings.createWorkout)
        }
      }
    }

    itemsIndexed(detail.workouts, key = { _, w -> w.template.id }) { wIdx, wtWithEx ->
      val wt = wtWithEx.template
      SectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(wt.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (wt.description.isNotBlank()) {
              Text(wt.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
          Row {
            if (wIdx > 0) {
              IconButton(onClick = {
                val ids = detail.workouts.map { it.template.id }.toMutableList()
                val moved = ids.removeAt(wIdx)
                ids.add(wIdx - 1, moved)
                viewModel.moveWorkoutOrder(detail.program.id, ids)
              }) {
                Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
              }
            }
            if (wIdx < detail.workouts.lastIndex) {
              IconButton(onClick = {
                val ids = detail.workouts.map { it.template.id }.toMutableList()
                val moved = ids.removeAt(wIdx)
                ids.add(wIdx + 1, moved)
                viewModel.moveWorkoutOrder(detail.program.id, ids)
              }) {
                Icon(Icons.Filled.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
              }
            }
            IconButton(onClick = { renamingWorkout = wt }) {
              Icon(Icons.Filled.Edit, contentDescription = strings.renameWorkout, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { viewModel.duplicateWorkout(wt.id, if (lang == AppLanguage.ARABIC) "نسخة" else "Copy") }) {
              Icon(Icons.Filled.ContentCopy, contentDescription = strings.duplicateWorkout, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { deletingWorkout = wt }) {
              Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
            }
          }
        }

        // Exercises in this workout
        wtWithEx.exercises.forEach { exDet ->
          val wte = exDet.templateExercise
          val sectionEnum = runCatching { WorkoutSectionType.valueOf(wte.sectionType) }.getOrDefault(WorkoutSectionType.MAIN)
          val exName = if (lang == AppLanguage.ARABIC) {
            exDet.exercise?.nameAr ?: wte.exerciseNameSnapshot
          } else {
            exDet.exercise?.nameEn ?: wte.exerciseNameSnapshot
          }
          val targets = if ((wte.targetDurationSec ?: 0) > 0) {
            "${wte.targetSets} × ${wte.targetDurationSec}s • ${wte.restSeconds}s"
          } else {
            "${wte.targetSets} × ${wte.targetRepsMin}-${wte.targetRepsMax} • ${wte.restSeconds}s"
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
              .fillMaxWidth()
              .clickable { editingTemplateExercise = wte }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(exName, style = MaterialTheme.typography.titleSmall)
                Text(
                  text = "${strings.sectionLabel(sectionEnum, lang)} • $targets",
                  style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              IconButton(onClick = { viewModel.moveWorkoutExercise(wt.id, wte.id, true) }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
              }
              IconButton(onClick = { viewModel.moveWorkoutExercise(wt.id, wte.id, false) }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
              }
              IconButton(onClick = { replacingTemplateExercise = wte }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = strings.replaceExercise, modifier = Modifier.size(16.dp))
              }
              IconButton(onClick = { viewModel.removeExerciseFromWorkout(wte.id) }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = strings.delete, modifier = Modifier.size(16.dp))
              }
            }
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { addingExerciseToWorkoutId = wt.id },
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.size(4.dp))
            Text(strings.addExercise)
          }
          Button(
            onClick = { onStartWorkout(wt.id) },
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.size(4.dp))
            Text(strings.startWorkout)
          }
        }
      }
    }
  }

  if (showCreateWorkout) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showCreateWorkout = false },
      title = { Text(strings.createWorkout) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.renameWorkout) }, singleLine = true)
          OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(strings.notes) })
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (name.isNotBlank()) {
              viewModel.createWorkout(detail.program.id, name, desc)
              showCreateWorkout = false
            }
          }
        ) { Text(strings.save) }
      },
      dismissButton = { TextButton(onClick = { showCreateWorkout = false }) { Text(strings.cancel) } }
    )
  }

  renamingWorkout?.let { wt ->
    var name by remember(wt.id) { mutableStateOf(wt.name) }
    AlertDialog(
      onDismissRequest = { renamingWorkout = null },
      title = { Text(strings.renameWorkout) },
      text = { OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true) },
      confirmButton = {
        Button(onClick = {
          if (name.isNotBlank()) {
            viewModel.renameWorkout(wt.id, name)
            renamingWorkout = null
          }
        }) { Text(strings.save) }
      },
      dismissButton = { TextButton(onClick = { renamingWorkout = null }) { Text(strings.cancel) } }
    )
  }

  deletingWorkout?.let { wt ->
    ConfirmActionDialog(
      title = strings.delete,
      message = "${strings.delete} '${wt.name}'?",
      confirmLabel = strings.delete,
      cancelLabel = strings.cancel,
      onConfirm = {
        viewModel.deleteWorkout(wt.id)
        deletingWorkout = null
      },
      onDismiss = { deletingWorkout = null }
    )
  }

  addingExerciseToWorkoutId?.let { targetWtId ->
    AddExerciseToWorkoutDialog(
      exercises = state.allExercises,
      lang = lang,
      defaultRestSec = state.settings.defaultRestSeconds,
      onAdd = { ex, section, sets, repsMin, repsMax, durationSec, restSec ->
        viewModel.addExerciseToWorkout(targetWtId, ex, section, sets, repsMin, repsMax, durationSec, restSec)
        addingExerciseToWorkoutId = null
      },
      onDismiss = { addingExerciseToWorkoutId = null }
    )
  }

  replacingTemplateExercise?.let { wte ->
    ExerciseQuickPickerDialog(
      title = strings.replaceExercise,
      exercises = state.allExercises,
      lang = lang,
      onSelect = { newEx ->
        viewModel.replaceExerciseInWorkout(wte.id, newEx)
        replacingTemplateExercise = null
      },
      onDismiss = { replacingTemplateExercise = null }
    )
  }

  editingTemplateExercise?.let { wte ->
    EditTemplateExerciseDialog(
      item = wte,
      lang = lang,
      onSave = { updated ->
        viewModel.updateTemplateExercise(updated)
        editingTemplateExercise = null
      },
      onDismiss = { editingTemplateExercise = null }
    )
  }
}

@Composable
private fun ProgramEditDialog(
  title: String,
  initialName: String,
  initialDesc: String,
  initialFocus: String,
  initialNotes: String,
  showActivateToggle: Boolean,
  onConfirm: (String, String, String, String, Boolean) -> Unit,
  onDismiss: () -> Unit
) {
  val strings = LocalStrings.current
  var name by remember { mutableStateOf(initialName) }
  var desc by remember { mutableStateOf(initialDesc) }
  var focus by remember { mutableStateOf(initialFocus) }
  var notes by remember { mutableStateOf(initialNotes) }
  var activate by remember { mutableStateOf(true) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.programName) }, singleLine = true)
        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(strings.programDescription) })
        OutlinedTextField(value = focus, onValueChange = { focus = it }, label = { Text(strings.trainingFocus) }, singleLine = true)
        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(strings.notes) })
        if (showActivateToggle) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = activate, onCheckedChange = { activate = it })
            Text(strings.activateProgram)
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = { if (name.isNotBlank()) onConfirm(name, desc, focus, notes, activate) }) {
        Text(strings.save)
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
  )
}

@Composable
private fun AddExerciseToWorkoutDialog(
  exercises: List<ExerciseEntity>,
  lang: AppLanguage,
  defaultRestSec: Int,
  onAdd: (ExerciseEntity, WorkoutSectionType, Int, Int, Int, Int?, Int) -> Unit,
  onDismiss: () -> Unit
) {
  val strings = LocalStrings.current
  var selectedSection by remember { mutableStateOf(WorkoutSectionType.MAIN) }
  var setsText by remember { mutableStateOf("3") }
  var repsMinText by remember { mutableStateOf("8") }
  var repsMaxText by remember { mutableStateOf("12") }
  var restText by remember { mutableStateOf(defaultRestSec.toString()) }
  var query by remember { mutableStateOf("") }

  val filtered = remember(query, exercises) {
    val q = query.trim().lowercase()
    if (q.isBlank()) exercises
    else exercises.filter { it.nameEn.lowercase().contains(q) || it.nameAr.lowercase().contains(q) }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.addExercise) },
    text = {
      Column(modifier = Modifier.height(400.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          WorkoutSectionType.entries.forEach { sec ->
            FilterChip(
              selected = selectedSection == sec,
              onClick = { selectedSection = sec },
              label = { Text(strings.sectionLabel(sec, lang), maxLines = 1) }
            )
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = setsText, onValueChange = { setsText = it.filter(Char::isDigit) }, label = { Text(strings.setsLabel) }, modifier = Modifier.weight(1f), singleLine = true)
          OutlinedTextField(value = repsMinText, onValueChange = { repsMinText = it.filter(Char::isDigit) }, label = { Text("Min") }, modifier = Modifier.weight(1f), singleLine = true)
          OutlinedTextField(value = repsMaxText, onValueChange = { repsMaxText = it.filter(Char::isDigit) }, label = { Text("Max") }, modifier = Modifier.weight(1f), singleLine = true)
          OutlinedTextField(value = restText, onValueChange = { restText = it.filter(Char::isDigit) }, label = { Text(strings.restSecLabel) }, modifier = Modifier.weight(1f), singleLine = true)
        }
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text(strings.search) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          items(filtered, key = { it.id }) { ex ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  val s = setsText.toIntOrNull()?.coerceIn(1, 20) ?: 3
                  val rMin = repsMinText.toIntOrNull()?.coerceIn(1, 200) ?: 8
                  val rMax = repsMaxText.toIntOrNull()?.coerceIn(rMin, 200) ?: rMin
                  val rSec = restText.toIntOrNull()?.coerceIn(10, 600) ?: defaultRestSec
                  val dur = if (ex.exerciseType == "DURATION") 30 else null
                  onAdd(ex, selectedSection, s, rMin, rMax, dur, rSec)
                }
            ) {
              Text(
                text = if (lang == AppLanguage.ARABIC) "${ex.nameAr} (${ex.nameEn})" else ex.nameEn,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(10.dp)
              )
            }
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text(strings.close) } }
  )
}

@Composable
private fun EditTemplateExerciseDialog(
  item: WorkoutTemplateExerciseEntity,
  lang: AppLanguage,
  onSave: (WorkoutTemplateExerciseEntity) -> Unit,
  onDismiss: () -> Unit
) {
  val strings = LocalStrings.current
  var section by remember(item.id) {
    mutableStateOf(runCatching { WorkoutSectionType.valueOf(item.sectionType) }.getOrDefault(WorkoutSectionType.MAIN))
  }
  var sets by remember(item.id) { mutableStateOf(item.targetSets.toString()) }
  var repsMin by remember(item.id) { mutableStateOf(item.targetRepsMin.toString()) }
  var repsMax by remember(item.id) { mutableStateOf(item.targetRepsMax.toString()) }
  var duration by remember(item.id) { mutableStateOf(item.targetDurationSec?.toString() ?: "") }
  var rest by remember(item.id) { mutableStateOf(item.restSeconds.toString()) }
  var assisted by remember(item.id) { mutableStateOf(item.isAssisted) }
  var notes by remember(item.id) { mutableStateOf(item.notes) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(item.exerciseNameSnapshot) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          WorkoutSectionType.entries.forEach { sec ->
            FilterChip(
              selected = section == sec,
              onClick = { section = sec },
              label = { Text(strings.sectionLabel(sec, lang), maxLines = 1) }
            )
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = sets, onValueChange = { sets = it.filter(Char::isDigit) }, label = { Text(strings.setsLabel) }, modifier = Modifier.weight(1f), singleLine = true)
          OutlinedTextField(value = repsMin, onValueChange = { repsMin = it.filter(Char::isDigit) }, label = { Text("Min") }, modifier = Modifier.weight(1f), singleLine = true)
          OutlinedTextField(value = repsMax, onValueChange = { repsMax = it.filter(Char::isDigit) }, label = { Text("Max") }, modifier = Modifier.weight(1f), singleLine = true)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = duration, onValueChange = { duration = it.filter(Char::isDigit) }, label = { Text(strings.durationSecLabel) }, modifier = Modifier.weight(1f), singleLine = true)
          OutlinedTextField(value = rest, onValueChange = { rest = it.filter(Char::isDigit) }, label = { Text(strings.restSecLabel) }, modifier = Modifier.weight(1f), singleLine = true)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = assisted, onCheckedChange = { assisted = it })
          Text(strings.assistedLabel)
        }
        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(strings.notes) })
      }
    },
    confirmButton = {
      Button(onClick = {
        val s = sets.toIntOrNull()?.coerceIn(1, 20) ?: item.targetSets
        val rMin = repsMin.toIntOrNull()?.coerceIn(1, 200) ?: item.targetRepsMin
        val rMax = repsMax.toIntOrNull()?.coerceIn(rMin, 200) ?: rMin
        val d = duration.toIntOrNull()?.takeIf { it > 0 }
        val r = rest.toIntOrNull()?.coerceIn(5, 600) ?: item.restSeconds
        onSave(
          item.copy(
            sectionType = section.name,
            targetSets = s,
            targetRepsMin = rMin,
            targetRepsMax = rMax,
            targetDurationSec = d,
            restSeconds = r,
            isAssisted = assisted,
            notes = notes
          )
        )
      }) { Text(strings.save) }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
  )
}
