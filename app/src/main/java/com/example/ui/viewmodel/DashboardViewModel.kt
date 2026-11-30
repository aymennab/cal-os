package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.RecoveryCheckInEntity
import com.example.data.local.entity.TrainingProgramEntity
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.repository.CalisthenicsRepository
import com.example.domain.analytics.AnalyticsEngine
import com.example.domain.model.AppLanguage
import com.example.domain.model.DayOverview
import com.example.domain.model.DayStatus
import com.example.domain.model.ExperienceLevel
import com.example.domain.model.SessionStatus
import com.example.domain.model.UserSettings
import com.example.domain.util.DateUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
  val isLoading: Boolean = true,
  val settings: UserSettings = UserSettings(),
  val todayEpochDay: Long = DateUtil.todayEpochDay(),
  val activeProgram: TrainingProgramEntity? = null,
  val todayOverview: DayOverview? = null,
  val weekOverviews: List<DayOverview> = emptyList(),
  val completedThisWeek: Int = 0,
  val totalCompletedDays: Int = 0,
  val weeklyConsistencyPercent: Int = 0,
  val upcomingWorkout: DayOverview? = null,
  val recentSessions: List<WorkoutSessionEntity> = emptyList(),
  val unfinishedSession: WorkoutSessionEntity? = null,
  val todayCheckIn: RecoveryCheckInEntity? = null,
  val workoutExercisesPreview: List<String> = emptyList()
)

class DashboardViewModel(
  private val repository: CalisthenicsRepository
) : ViewModel() {

  private val refreshTicker = MutableStateFlow(0)

  val uiState: StateFlow<DashboardUiState> = combine(
    repository.settingsFlow,
    repository.activeProgramFlow,
    repository.observeActiveProgramFullDetail(),
    repository.allSessionsFlow,
    repository.activeSessionFlow,
    repository.allCheckInsFlow,
    refreshTicker
  ) { arr ->
    val settings = arr[0] as UserSettings
    val activeProgram = arr[1] as TrainingProgramEntity?
    val programDetail = arr[2] as com.example.domain.model.ProgramFullDetail?
    @Suppress("UNCHECKED_CAST")
    val allSessions = arr[3] as List<WorkoutSessionEntity>
    val activeSession = arr[4] as WorkoutSessionEntity?
    @Suppress("UNCHECKED_CAST")
    val checkIns = arr[5] as List<RecoveryCheckInEntity>

    val today = DateUtil.todayEpochDay()
    val completedSessions = allSessions.filter { it.status == SessionStatus.COMPLETED.name }
    val slots = programDetail?.scheduleSlots.orEmpty()
    val exceptions = programDetail?.exceptions.orEmpty()
    val workoutsById = programDetail?.workouts?.associate { it.template.id to it.template }.orEmpty()

    val todayOverview = AnalyticsEngine.resolveDayOverview(
      epochDay = today,
      todayEpochDay = today,
      activeProgram = activeProgram,
      slots = slots,
      exceptions = exceptions,
      workoutsById = workoutsById,
      completedSessions = completedSessions,
      language = settings.language
    )

    val weekStart = DateUtil.startOfWeekEpochDay(today, settings.weekStartDay)
    val weekOverviews = (0..6).map { offset ->
      AnalyticsEngine.resolveDayOverview(
        epochDay = weekStart + offset,
        todayEpochDay = today,
        activeProgram = activeProgram,
        slots = slots,
        exceptions = exceptions,
        workoutsById = workoutsById,
        completedSessions = completedSessions,
        language = settings.language
      )
    }

    val completedThisWeek = weekOverviews.count { it.status == DayStatus.COMPLETED }
    val scheduledThisWeek = weekOverviews.count {
      it.status == DayStatus.COMPLETED || it.status == DayStatus.PLANNED ||
        it.status == DayStatus.MISSED || (it.status == DayStatus.RESCHEDULED && it.workoutTemplateId != null)
    }
    val weeklyConsistency = if (scheduledThisWeek == 0) {
      if (completedThisWeek > 0) 100 else 0
    } else {
      ((completedThisWeek * 100f) / scheduledThisWeek).toInt().coerceIn(0, 100)
    }

    val totalCompletedDays = completedSessions.map { it.dateEpochDay }.distinct().size

    val upcoming = (1..7).firstNotNullOfOrNull { delta ->
      val d = AnalyticsEngine.resolveDayOverview(
        epochDay = today + delta,
        todayEpochDay = today,
        activeProgram = activeProgram,
        slots = slots,
        exceptions = exceptions,
        workoutsById = workoutsById,
        completedSessions = completedSessions,
        language = settings.language
      )
      if ((d.status == DayStatus.PLANNED || d.status == DayStatus.RESCHEDULED) && d.workoutTemplateId != null) d else null
    }

    val preview = todayOverview.workoutTemplateId?.let { wtId ->
      programDetail?.workouts?.firstOrNull { it.template.id == wtId }?.exercises?.map { det ->
        if (settings.language == AppLanguage.ARABIC) {
          det.exercise?.nameAr ?: det.templateExercise.exerciseNameSnapshot
        } else {
          det.exercise?.nameEn ?: det.templateExercise.exerciseNameSnapshot
        }
      }
    }.orEmpty()

    DashboardUiState(
      isLoading = false,
      settings = settings,
      todayEpochDay = today,
      activeProgram = activeProgram,
      todayOverview = todayOverview,
      weekOverviews = weekOverviews,
      completedThisWeek = completedThisWeek,
      totalCompletedDays = totalCompletedDays,
      weeklyConsistencyPercent = weeklyConsistency,
      upcomingWorkout = upcoming,
      recentSessions = completedSessions.take(5),
      unfinishedSession = activeSession,
      todayCheckIn = checkIns.firstOrNull { it.dateEpochDay == today },
      workoutExercisesPreview = preview
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())

  fun startWorkout(templateId: String, onStarted: (String) -> Unit) {
    viewModelScope.launch {
      val id = repository.startWorkoutSessionFromTemplate(templateId)
      onStarted(id)
    }
  }

  fun startFreestyleWorkout(name: String, exercises: List<ExerciseEntity>, onStarted: (String) -> Unit) {
    viewModelScope.launch {
      val id = repository.startCustomFreestyleSession(name, exercises)
      onStarted(id)
    }
  }

  fun completeOnboarding(
    language: AppLanguage,
    experience: ExperienceLevel,
    availableEquipmentIds: Set<String>,
    preferredDaysIso: Set<Int>,
    preferredHour: Int,
    preferredMinute: Int
  ) {
    viewModelScope.launch {
      repository.completeOnboarding(
        language = language,
        experience = experience,
        availableEquipmentIds = availableEquipmentIds,
        preferredDaysIso = preferredDaysIso,
        preferredHour = preferredHour,
        preferredMinute = preferredMinute
      )
      refreshTicker.value++
    }
  }

  fun skipOnboarding() {
    viewModelScope.launch {
      repository.updateSettings { it.copy(onboardingCompleted = true) }
    }
  }

  class Factory(private val repository: CalisthenicsRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      DashboardViewModel(repository) as T
  }
}
