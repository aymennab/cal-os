package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.CustomEquipmentEntity
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.WorkoutTemplateEntity
import com.example.data.repository.CalisthenicsRepository
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.ExerciseDetailFull
import com.example.domain.model.ExerciseType
import com.example.domain.model.MovementPattern
import com.example.domain.model.MuscleCategory
import com.example.domain.model.UserSettings
import com.example.domain.model.WorkoutSectionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class ExercisesFilterState(
  val query: String = "",
  val muscle: MuscleCategory? = null,
  val equipmentKey: String? = null,
  val myEquipmentOnly: Boolean = false,
  val difficulty: DifficultyLevel? = null,
  val pattern: MovementPattern? = null,
  val exerciseType: ExerciseType? = null,
  val favoritesOnly: Boolean = false,
  val showHidden: Boolean = false
)

data class ExercisesUiState(
  val filteredExercises: List<ExerciseEntity> = emptyList(),
  val allExercises: List<ExerciseEntity> = emptyList(),
  val equipmentItems: List<CustomEquipmentEntity> = emptyList(),
  val activeProgramWorkouts: List<WorkoutTemplateEntity> = emptyList(),
  val filter: ExercisesFilterState = ExercisesFilterState(),
  val selectedDetail: ExerciseDetailFull? = null,
  val settings: UserSettings = UserSettings()
)

class ExercisesViewModel(
  private val repository: CalisthenicsRepository
) : ViewModel() {

  private val filterFlow = MutableStateFlow(ExercisesFilterState())
  private val detailFlow = MutableStateFlow<ExerciseDetailFull?>(null)

  val uiState: StateFlow<ExercisesUiState> = combine(
    repository.allExercisesFlow,
    repository.allEquipmentFlow,
    repository.observeActiveProgramFullDetail(),
    filterFlow,
    detailFlow,
    repository.settingsFlow
  ) { arr ->
    @Suppress("UNCHECKED_CAST")
    val all = arr[0] as List<ExerciseEntity>
    @Suppress("UNCHECKED_CAST")
    val equipment = arr[1] as List<CustomEquipmentEntity>
    val activeProg = arr[2] as com.example.domain.model.ProgramFullDetail?
    val filter = arr[3] as ExercisesFilterState
    val detail = arr[4] as ExerciseDetailFull?
    val settings = arr[5] as UserSettings

    val availableKeys = equipment.filter { it.isAvailable }.map { it.key }.toSet() + "NONE"
    val q = filter.query.trim().lowercase()

    val filtered = all.filter { ex ->
      if (!filter.showHidden && ex.isHidden) return@filter false
      if (filter.favoritesOnly && !ex.isFavorite) return@filter false
      if (filter.muscle != null) {
        val matchesPrimary = ex.primaryMuscle == filter.muscle.name
        val matchesSecondary = ex.secondaryMusclesCsv.split(",").any { it.trim() == filter.muscle.name }
        if (!matchesPrimary && !matchesSecondary) return@filter false
      }
      if (filter.difficulty != null && ex.difficulty != filter.difficulty.name) return@filter false
      if (filter.pattern != null && ex.movementCategory != filter.pattern.name) return@filter false
      if (filter.exerciseType != null && ex.exerciseType != filter.exerciseType.name) return@filter false

      val eqTokens = ex.equipmentCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
      if (filter.equipmentKey != null && filter.equipmentKey !in eqTokens) return@filter false
      if (filter.myEquipmentOnly && eqTokens.isNotEmpty() && eqTokens.none { it in availableKeys }) return@filter false

      if (q.isNotBlank()) {
        val hit = ex.nameEn.lowercase().contains(q) ||
          ex.nameAr.lowercase().contains(q) ||
          ex.primaryMuscle.lowercase().contains(q)
        if (!hit) return@filter false
      }
      true
    }

    ExercisesUiState(
      filteredExercises = filtered,
      allExercises = all,
      equipmentItems = equipment,
      activeProgramWorkouts = activeProg?.workouts?.map { it.template }.orEmpty(),
      filter = filter,
      selectedDetail = detail,
      settings = settings
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExercisesUiState())

  fun updateFilter(transform: (ExercisesFilterState) -> ExercisesFilterState) {
    filterFlow.value = transform(filterFlow.value)
  }

  fun openExerciseDetail(exerciseId: String) {
    viewModelScope.launch {
      detailFlow.value = repository.getExerciseDetail(exerciseId)
    }
  }

  fun closeExerciseDetail() {
    detailFlow.value = null
  }

  fun toggleFavorite(exercise: ExerciseEntity) {
    viewModelScope.launch {
      repository.toggleExerciseFavorite(exercise.id, !exercise.isFavorite)
      if (detailFlow.value?.exercise?.id == exercise.id) {
        detailFlow.value = repository.getExerciseDetail(exercise.id)
      }
    }
  }

  fun toggleHidden(exercise: ExerciseEntity) {
    viewModelScope.launch {
      repository.toggleExerciseHidden(exercise.id, !exercise.isHidden)
      if (detailFlow.value?.exercise?.id == exercise.id) {
        detailFlow.value = repository.getExerciseDetail(exercise.id)
      }
    }
  }

  fun updatePersonalNotes(exerciseId: String, notes: String) {
    viewModelScope.launch {
      repository.updateExercisePersonalNotes(exerciseId, notes)
      if (detailFlow.value?.exercise?.id == exerciseId) {
        detailFlow.value = repository.getExerciseDetail(exerciseId)
      }
    }
  }

  fun saveCustomExercise(
    existingId: String?,
    nameEn: String,
    nameAr: String,
    primaryMuscle: MuscleCategory,
    equipmentKey: String,
    difficulty: DifficultyLevel,
    pattern: MovementPattern,
    type: ExerciseType,
    instructions: String,
    mistakes: String,
    safety: String
  ) {
    viewModelScope.launch {
      val id = existingId ?: "ex_custom_${UUID.randomUUID().toString().take(8)}"
      val entity = ExerciseEntity(
        id = id,
        nameEn = nameEn.trim(),
        nameAr = nameAr.trim().ifBlank { nameEn.trim() },
        primaryMuscle = primaryMuscle.name,
        secondaryMusclesCsv = "",
        equipmentCsv = equipmentKey,
        difficulty = difficulty.name,
        movementCategory = pattern.name,
        exerciseType = type.name,
        instructionsEn = instructions.trim(),
        instructionsAr = instructions.trim(),
        commonMistakesEn = mistakes.trim(),
        commonMistakesAr = mistakes.trim(),
        safetyNotesEn = safety.trim(),
        safetyNotesAr = safety.trim(),
        isCustom = true
      )
      repository.saveCustomExercise(entity)
      if (detailFlow.value?.exercise?.id == id) {
        detailFlow.value = repository.getExerciseDetail(id)
      }
    }
  }

  fun deleteExercise(exerciseId: String) {
    viewModelScope.launch {
      repository.deleteExercise(exerciseId)
      if (detailFlow.value?.exercise?.id == exerciseId) {
        detailFlow.value = null
      }
    }
  }

  fun addExerciseToWorkout(templateId: String, exercise: ExerciseEntity) {
    viewModelScope.launch {
      repository.addExerciseToWorkout(
        workoutTemplateId = templateId,
        exercise = exercise,
        section = WorkoutSectionType.MAIN,
        sets = 3,
        repsMin = 8,
        repsMax = 12,
        durationSec = if (exercise.exerciseType == ExerciseType.DURATION.name) 30 else null,
        restSec = uiState.value.settings.defaultRestSeconds
      )
    }
  }

  fun toggleEquipment(id: String, available: Boolean) {
    viewModelScope.launch { repository.toggleEquipmentAvailability(id, available) }
  }

  fun addCustomEquipment(nameEn: String, nameAr: String) {
    viewModelScope.launch { repository.addCustomEquipment(nameEn, nameAr) }
  }

  fun deleteCustomEquipment(id: String) {
    viewModelScope.launch { repository.deleteCustomEquipment(id) }
  }

  class Factory(private val repository: CalisthenicsRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      ExercisesViewModel(repository) as T
  }
}
