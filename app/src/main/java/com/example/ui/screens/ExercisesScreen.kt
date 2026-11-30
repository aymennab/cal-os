package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ExerciseEntity
import com.example.domain.model.AppLanguage
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.ExerciseDetailFull
import com.example.domain.model.ExerciseType
import com.example.domain.model.MovementPattern
import com.example.domain.model.MuscleCategory
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.MovementPatternGlyph
import com.example.ui.components.SectionCard
import com.example.ui.i18n.LocalStrings
import com.example.ui.viewmodel.ExercisesUiState
import com.example.ui.viewmodel.ExercisesViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExercisesScreen(
  state: ExercisesUiState,
  viewModel: ExercisesViewModel
) {
  val strings = LocalStrings.current
  val lang = state.settings.language
  var showCreateEditDialog by remember { mutableStateOf<ExerciseEntity?>(null) }
  var creatingNew by remember { mutableStateOf(false) }
  var showEquipmentModal by remember { mutableStateOf(false) }
  var addToWorkoutExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
  var deleteConfirmExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
    ) {
      // Search + Top Actions
      Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(strings.navExercises, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { showEquipmentModal = true }) {
              Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.size(4.dp))
              Text(strings.equipmentProfileTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Button(
              onClick = { creatingNew = true },
              modifier = Modifier.testTag("exercises_create_custom_btn")
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.size(4.dp))
              Text(strings.add)
            }
          }
        }

        OutlinedTextField(
          value = state.filter.query,
          onValueChange = { q -> viewModel.updateFilter { it.copy(query = q) } },
          label = { Text(strings.exerciseSearchHint) },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("exercises_search_input")
        )

        // Filter Chips Row 1: Quick Toggles & Difficulty
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          item {
            FilterChip(
              selected = state.filter.myEquipmentOnly,
              onClick = { viewModel.updateFilter { it.copy(myEquipmentOnly = !it.myEquipmentOnly) } },
              label = { Text(strings.myEquipmentOnly) }
            )
          }
          item {
            FilterChip(
              selected = state.filter.favoritesOnly,
              onClick = { viewModel.updateFilter { it.copy(favoritesOnly = !it.favoritesOnly) } },
              label = { Text(strings.favoritesOnly) }
            )
          }
          item {
            FilterChip(
              selected = state.filter.showHidden,
              onClick = { viewModel.updateFilter { it.copy(showHidden = !it.showHidden) } },
              label = { Text(strings.showHidden) }
            )
          }
          items(DifficultyLevel.entries) { diff ->
            FilterChip(
              selected = state.filter.difficulty == diff,
              onClick = {
                viewModel.updateFilter { it.copy(difficulty = if (it.difficulty == diff) null else diff) }
              },
              label = { Text(strings.difficultyLabel(diff, lang)) }
            )
          }
          items(ExerciseType.entries) { typ ->
            FilterChip(
              selected = state.filter.exerciseType == typ,
              onClick = {
                viewModel.updateFilter { it.copy(exerciseType = if (it.exerciseType == typ) null else typ) }
              },
              label = { Text(strings.exerciseTypeLabel(typ, lang)) }
            )
          }
        }

        // Filter Chips Row 2: Muscle Categories
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          item {
            FilterChip(
              selected = state.filter.muscle == null,
              onClick = { viewModel.updateFilter { it.copy(muscle = null) } },
              label = { Text(strings.all) }
            )
          }
          items(MuscleCategory.entries) { muscle ->
            FilterChip(
              selected = state.filter.muscle == muscle,
              onClick = {
                viewModel.updateFilter { it.copy(muscle = if (it.muscle == muscle) null else muscle) }
              },
              label = { Text(strings.muscleLabel(muscle, lang)) }
            )
          }
        }
      }

      if (state.filteredExercises.isEmpty()) {
        SectionCard(modifier = Modifier.padding(16.dp)) {
          EmptyStateBox(icon = Icons.Filled.FitnessCenter, message = strings.noSessionsYet)
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(state.filteredExercises, key = { it.id }) { ex ->
            val muscleEnum = runCatching { MuscleCategory.valueOf(ex.primaryMuscle) }.getOrDefault(MuscleCategory.CORE)
            val diffEnum = runCatching { DifficultyLevel.valueOf(ex.difficulty) }.getOrDefault(DifficultyLevel.BEGINNER)
            val patternEnum = runCatching { MovementPattern.valueOf(ex.movementCategory) }.getOrDefault(MovementPattern.CORE_STABILITY)

            SectionCard(
              modifier = Modifier
                .clickable { viewModel.openExerciseDetail(ex.id) }
                .testTag("exercise_card_${ex.id}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                MovementPatternGlyph(pattern = patternEnum)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = if (lang == AppLanguage.ARABIC) ex.nameAr else ex.nameEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                  )
                  Text(
                    text = if (lang == AppLanguage.ARABIC) ex.nameEn else ex.nameAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    text = "${strings.muscleLabel(muscleEnum, lang)} • ${strings.difficultyLabel(diffEnum, lang)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                  )
                }
                IconButton(onClick = { viewModel.toggleFavorite(ex) }) {
                  Icon(
                    imageVector = if (ex.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = strings.favoritesOnly,
                    tint = if (ex.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  state.selectedDetail?.let { detail ->
    ExerciseDetailDialog(
      detail = detail,
      lang = lang,
      onToggleFavorite = { viewModel.toggleFavorite(detail.exercise) },
      onToggleHidden = { viewModel.toggleHidden(detail.exercise) },
      onSaveNotes = { notes -> viewModel.updatePersonalNotes(detail.exercise.id, notes) },
      onAddToWorkout = { addToWorkoutExercise = detail.exercise },
      onEditCustom = if (detail.exercise.isCustom) {
        { showCreateEditDialog = detail.exercise }
      } else null,
      onDelete = { deleteConfirmExercise = detail.exercise },
      onOpenRelated = { viewModel.openExerciseDetail(it.id) },
      onDismiss = { viewModel.closeExerciseDetail() }
    )
  }

  if (creatingNew || showCreateEditDialog != null) {
    CustomExerciseDialog(
      existing = showCreateEditDialog,
      lang = lang,
      onSave = { nameEn, nameAr, muscle, eqKey, diff, pattern, type, inst, mistakes, safety ->
        viewModel.saveCustomExercise(
          existingId = showCreateEditDialog?.id,
          nameEn = nameEn,
          nameAr = nameAr,
          primaryMuscle = muscle,
          equipmentKey = eqKey,
          difficulty = diff,
          pattern = pattern,
          type = type,
          instructions = inst,
          mistakes = mistakes,
          safety = safety
        )
        creatingNew = false
        showCreateEditDialog = null
      },
      onDismiss = {
        creatingNew = false
        showCreateEditDialog = null
      }
    )
  }

  if (showEquipmentModal) {
    EquipmentProfileDialog(
      state = state,
      viewModel = viewModel,
      onDismiss = { showEquipmentModal = false }
    )
  }

  addToWorkoutExercise?.let { ex ->
    AlertDialog(
      onDismissRequest = { addToWorkoutExercise = null },
      title = { Text(strings.addToWorkout) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          state.activeProgramWorkouts.forEach { wt ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  viewModel.addExerciseToWorkout(wt.id, ex)
                  addToWorkoutExercise = null
                }
            ) {
              Text(wt.name, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.titleSmall)
            }
          }
        }
      },
      confirmButton = { TextButton(onClick = { addToWorkoutExercise = null }) { Text(strings.close) } }
    )
  }

  deleteConfirmExercise?.let { ex ->
    ConfirmActionDialog(
      title = strings.delete,
      message = "${strings.delete} '${ex.nameEn}'? Historical workout logs remain intact.",
      confirmLabel = strings.delete,
      cancelLabel = strings.cancel,
      onConfirm = {
        viewModel.deleteExercise(ex.id)
        deleteConfirmExercise = null
      },
      onDismiss = { deleteConfirmExercise = null }
    )
  }
}

@Composable
private fun ExerciseDetailDialog(
  detail: ExerciseDetailFull,
  lang: AppLanguage,
  onToggleFavorite: () -> Unit,
  onToggleHidden: () -> Unit,
  onSaveNotes: (String) -> Unit,
  onAddToWorkout: () -> Unit,
  onEditCustom: (() -> Unit)?,
  onDelete: () -> Unit,
  onOpenRelated: (ExerciseEntity) -> Unit,
  onDismiss: () -> Unit
) {
  val strings = LocalStrings.current
  val ex = detail.exercise
  var notesText by remember(ex.id) { mutableStateOf(ex.personalNotes) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(if (lang == AppLanguage.ARABIC) ex.nameAr else ex.nameEn, style = MaterialTheme.typography.titleLarge)
          Text(if (lang == AppLanguage.ARABIC) ex.nameEn else ex.nameAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row {
          IconButton(onClick = onToggleFavorite) {
            Icon(
              imageVector = if (ex.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
              contentDescription = strings.favoritesOnly,
              tint = if (ex.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          IconButton(onClick = onToggleHidden) {
            Icon(
              imageVector = if (ex.isHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
              contentDescription = strings.showHidden
            )
          }
        }
      }
    },
    text = {
      LazyColumn(
        modifier = Modifier.height(380.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        item {
          Text(strings.instructionsTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
          Text(if (lang == AppLanguage.ARABIC) ex.instructionsAr else ex.instructionsEn, style = MaterialTheme.typography.bodySmall)
        }
        item {
          Text(strings.commonMistakesTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
          Text(if (lang == AppLanguage.ARABIC) ex.commonMistakesAr else ex.commonMistakesEn, style = MaterialTheme.typography.bodySmall)
        }
        item {
          Text(strings.safetyNotesTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
          Text(if (lang == AppLanguage.ARABIC) ex.safetyNotesAr else ex.safetyNotesEn, style = MaterialTheme.typography.bodySmall)
        }
        if (detail.easierVariations.isNotEmpty() || detail.harderVariations.isNotEmpty() || detail.alternatives.isNotEmpty()) {
          item {
            Text(strings.variationsTitle, style = MaterialTheme.typography.titleSmall)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              detail.easierVariations.forEach { rel ->
                Text(
                  text = "• ${strings.easierLabel}: ${if (lang == AppLanguage.ARABIC) rel.nameAr else rel.nameEn}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.clickable { onOpenRelated(rel) }
                )
              }
              detail.harderVariations.forEach { rel ->
                Text(
                  text = "• ${strings.harderLabel}: ${if (lang == AppLanguage.ARABIC) rel.nameAr else rel.nameEn}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.clickable { onOpenRelated(rel) }
                )
              }
              detail.alternatives.forEach { rel ->
                Text(
                  text = "• ${strings.alternativesLabel}: ${if (lang == AppLanguage.ARABIC) rel.nameAr else rel.nameEn}",
                  style = MaterialTheme.typography.bodySmall,
                  modifier = Modifier.clickable { onOpenRelated(rel) }
                )
              }
            }
          }
        }
        item {
          OutlinedTextField(
            value = notesText,
            onValueChange = { notesText = it },
            label = { Text(strings.personalNotesLabel) },
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(Modifier.height(4.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onSaveNotes(notesText) }) { Text(strings.save) }
            if (onEditCustom != null) {
              OutlinedButton(onClick = onEditCustom) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text(strings.edit)
              }
            }
            OutlinedButton(onClick = onDelete) {
              Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = onAddToWorkout) { Text(strings.addToWorkout) }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.close) }
    }
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomExerciseDialog(
  existing: ExerciseEntity?,
  lang: AppLanguage,
  onSave: (String, String, MuscleCategory, String, DifficultyLevel, MovementPattern, ExerciseType, String, String, String) -> Unit,
  onDismiss: () -> Unit
) {
  val strings = LocalStrings.current
  var nameEn by remember { mutableStateOf(existing?.nameEn ?: "") }
  var nameAr by remember { mutableStateOf(existing?.nameAr ?: "") }
  var muscle by remember {
    mutableStateOf(existing?.let { runCatching { MuscleCategory.valueOf(it.primaryMuscle) }.getOrNull() } ?: MuscleCategory.CHEST)
  }
  var difficulty by remember {
    mutableStateOf(existing?.let { runCatching { DifficultyLevel.valueOf(it.difficulty) }.getOrNull() } ?: DifficultyLevel.BEGINNER)
  }
  var pattern by remember {
    mutableStateOf(existing?.let { runCatching { MovementPattern.valueOf(it.movementCategory) }.getOrNull() } ?: MovementPattern.HORIZONTAL_PUSH)
  }
  var type by remember {
    mutableStateOf(existing?.let { runCatching { ExerciseType.valueOf(it.exerciseType) }.getOrNull() } ?: ExerciseType.REPS)
  }
  var instructions by remember { mutableStateOf(existing?.instructionsEn ?: "") }
  var mistakes by remember { mutableStateOf(existing?.commonMistakesEn ?: "") }
  var safety by remember { mutableStateOf(existing?.safetyNotesEn ?: "") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.createCustomExercise) },
    text = {
      LazyColumn(modifier = Modifier.height(380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Name (EN)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = nameAr, onValueChange = { nameAr = it }, label = { Text("الاسم (AR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MuscleCategory.entries.take(7).forEach { m ->
              FilterChip(selected = muscle == m, onClick = { muscle = m }, label = { Text(strings.muscleLabel(m, lang)) })
            }
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ExerciseType.entries.forEach { t ->
              FilterChip(selected = type == t, onClick = { type = t }, label = { Text(strings.exerciseTypeLabel(t, lang)) })
            }
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DifficultyLevel.entries.forEach { d ->
              FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(strings.difficultyLabel(d, lang)) })
            }
          }
        }
        item {
          OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text(strings.instructionsTitle) }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = mistakes, onValueChange = { mistakes = it }, label = { Text(strings.commonMistakesTitle) }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = safety, onValueChange = { safety = it }, label = { Text(strings.safetyNotesTitle) }, modifier = Modifier.fillMaxWidth())
        }
      }
    },
    confirmButton = {
      Button(onClick = {
        if (nameEn.isNotBlank() || nameAr.isNotBlank()) {
          val en = nameEn.ifBlank { nameAr }
          val ar = nameAr.ifBlank { nameEn }
          onSave(en, ar, muscle, "NONE", difficulty, pattern, type, instructions, mistakes, safety)
        }
      }) { Text(strings.save) }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
  )
}

@Composable
private fun EquipmentProfileDialog(
  state: ExercisesUiState,
  viewModel: ExercisesViewModel,
  onDismiss: () -> Unit
) {
  val strings = LocalStrings.current
  val lang = state.settings.language
  var newEqName by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.equipmentProfileTitle) },
    text = {
      Column(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          items(state.equipmentItems, key = { it.id }) { eq ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Checkbox(
                  checked = eq.isAvailable,
                  onCheckedChange = { viewModel.toggleEquipment(eq.id, it) }
                )
                Text(if (lang == AppLanguage.ARABIC) eq.nameAr else eq.nameEn)
              }
              if (!eq.isBuiltIn) {
                IconButton(onClick = { viewModel.deleteCustomEquipment(eq.id) }) {
                  Icon(Icons.Filled.Delete, contentDescription = strings.delete, modifier = Modifier.size(18.dp))
                }
              }
            }
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          OutlinedTextField(
            value = newEqName,
            onValueChange = { newEqName = it },
            label = { Text(strings.addCustomEquipment) },
            singleLine = true,
            modifier = Modifier.weight(1f)
          )
          Button(onClick = {
            if (newEqName.isNotBlank()) {
              viewModel.addCustomEquipment(newEqName, newEqName)
              newEqName = ""
            }
          }) { Text(strings.add) }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text(strings.done) } }
  )
}
