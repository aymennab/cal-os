package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.SkillStageEntity
import com.example.data.repository.CalisthenicsRepository
import com.example.domain.model.SkillFull
import com.example.domain.model.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SkillsUiState(
  val skills: List<SkillFull> = emptyList(),
  val allExercises: List<ExerciseEntity> = emptyList(),
  val settings: UserSettings = UserSettings()
)

class SkillsViewModel(
  private val repository: CalisthenicsRepository
) : ViewModel() {

  val uiState: StateFlow<SkillsUiState> = combine(
    repository.allSkillsFullFlow,
    repository.allExercisesFlow,
    repository.settingsFlow
  ) { skills, exercises, settings ->
    SkillsUiState(
      skills = skills,
      allExercises = exercises.filter { !it.isHidden },
      settings = settings
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SkillsUiState())

  fun createSkill(
    nameEn: String,
    nameAr: String,
    personalGoal: String,
    completionCriteria: String,
    linkedExerciseId: String?,
    stageTitles: List<String>
  ) {
    viewModelScope.launch {
      repository.createSkill(nameEn, nameAr, personalGoal, completionCriteria, linkedExerciseId, stageTitles)
    }
  }

  fun addStage(skillId: String, titleEn: String, titleAr: String, prereqNote: String) {
    viewModelScope.launch {
      repository.addSkillStage(skillId, titleEn, titleAr, prereqNote)
    }
  }

  fun setCurrentStage(skillId: String, stageIndex: Int) {
    viewModelScope.launch {
      repository.setSkillCurrentStage(skillId, stageIndex)
    }
  }

  fun toggleStageCompleted(stage: SkillStageEntity) {
    viewModelScope.launch {
      repository.toggleSkillStageCompleted(stage)
    }
  }

  fun updateSkillGoalAndCriteria(skillId: String, goal: String, criteria: String, notes: String) {
    viewModelScope.launch {
      repository.updateSkillGoalAndCriteria(skillId, goal, criteria, notes)
    }
  }

  fun logPractice(skillId: String, stageId: String?, durationSec: Int, quality: Int, notes: String) {
    viewModelScope.launch {
      repository.logSkillPractice(skillId, stageId, durationSec, quality, notes)
    }
  }

  class Factory(private val repository: CalisthenicsRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      SkillsViewModel(repository) as T
  }
}
