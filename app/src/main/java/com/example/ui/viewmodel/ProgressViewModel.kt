package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.RecoveryCheckInEntity
import com.example.data.local.entity.SessionExerciseRecordEntity
import com.example.data.local.entity.SetRecordEntity
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.repository.CalisthenicsRepository
import com.example.domain.analytics.AnalyticsEngine
import com.example.domain.model.AnalyticsRange
import com.example.domain.model.ConsistencyAnalytics
import com.example.domain.model.ExerciseAnalyticsSummary
import com.example.domain.model.ProgramFullDetail
import com.example.domain.model.ProgressionSuggestion
import com.example.domain.model.RecoveryTrendPoint
import com.example.domain.model.UserSettings
import com.example.domain.util.DateUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProgressUiState(
  val range: AnalyticsRange = AnalyticsRange.LAST_30_DAYS,
  val customStartEpochDay: Long = DateUtil.todayEpochDay() - 29,
  val customEndEpochDay: Long = DateUtil.todayEpochDay(),
  val consistency: ConsistencyAnalytics = ConsistencyAnalytics(0, 0, 0, 0, 0, 0, 0, 0, emptyList()),
  val exerciseSummaries: List<ExerciseAnalyticsSummary> = emptyList(),
  val selectedExerciseKey: String? = null,
  val progressionSuggestions: List<ProgressionSuggestion> = emptyList(),
  val recoveryTrends: List<RecoveryTrendPoint> = emptyList(),
  val todayCheckIn: RecoveryCheckInEntity? = null,
  val settings: UserSettings = UserSettings()
)

class ProgressViewModel(
  private val repository: CalisthenicsRepository
) : ViewModel() {

  private val rangeFlow = MutableStateFlow(AnalyticsRange.LAST_30_DAYS)
  private val customStartFlow = MutableStateFlow(DateUtil.todayEpochDay() - 29)
  private val customEndFlow = MutableStateFlow(DateUtil.todayEpochDay())
  private val selectedExerciseKeyFlow = MutableStateFlow<String?>(null)

  val uiState: StateFlow<ProgressUiState> = combine(
    rangeFlow,
    customStartFlow,
    customEndFlow,
    selectedExerciseKeyFlow,
    repository.settingsFlow,
    repository.observeActiveProgramFullDetail(),
    repository.allSessionsFlow,
    repository.allSessionExercisesFlow,
    repository.allSetRecordsFlow,
    repository.allExercisesFlow,
    repository.allCheckInsFlow
  ) { arr ->
    val range = arr[0] as AnalyticsRange
    val customStart = arr[1] as Long
    val customEnd = arr[2] as Long
    val chosenExKey = arr[3] as String?
    val settings = arr[4] as UserSettings
    val activeProg = arr[5] as ProgramFullDetail?
    @Suppress("UNCHECKED_CAST")
    val sessions = arr[6] as List<WorkoutSessionEntity>
    @Suppress("UNCHECKED_CAST")
    val sessionExercises = arr[7] as List<SessionExerciseRecordEntity>
    @Suppress("UNCHECKED_CAST")
    val setRecords = arr[8] as List<SetRecordEntity>
    @Suppress("UNCHECKED_CAST")
    val exercises = arr[9] as List<ExerciseEntity>
    @Suppress("UNCHECKED_CAST")
    val checkIns = arr[10] as List<RecoveryCheckInEntity>

    val today = DateUtil.todayEpochDay()
    val (startDay, endDay) = AnalyticsEngine.dateBoundsForRange(range, today, customStart, customEnd, sessions)
    val workoutsById = activeProg?.workouts?.associate { it.template.id to it.template }.orEmpty()
    val consistency = AnalyticsEngine.computeConsistencyAnalytics(
      startEpochDay = startDay,
      endEpochDay = endDay,
      todayEpochDay = today,
      weekStartDay = settings.weekStartDay,
      activeProgram = activeProg?.program,
      slots = activeProg?.scheduleSlots.orEmpty(),
      exceptions = activeProg?.exceptions.orEmpty(),
      workoutsById = workoutsById,
      allSessions = sessions,
      language = settings.language
    )

    val exMap = exercises.associateBy { it.id }
    val exerciseSummaries = AnalyticsEngine.computeExerciseAnalytics(
      startEpochDay = startDay,
      endEpochDay = endDay,
      allSessions = sessions,
      allExerciseRecords = sessionExercises,
      allSetRecords = setRecords,
      exercisesById = exMap
    )

    val suggestions = AnalyticsEngine.computeProgressionSuggestions(
      todayEpochDay = today,
      allSessions = sessions,
      allExerciseRecords = sessionExercises,
      allSetRecords = setRecords,
      exercisesById = exMap
    )

    val trends = AnalyticsEngine.computeRecoveryTrends(checkIns, sessions)

    ProgressUiState(
      range = range,
      customStartEpochDay = startDay,
      customEndEpochDay = endDay,
      consistency = consistency,
      exerciseSummaries = exerciseSummaries,
      selectedExerciseKey = chosenExKey ?: exerciseSummaries.firstOrNull()?.exerciseKey,
      progressionSuggestions = suggestions,
      recoveryTrends = trends,
      todayCheckIn = checkIns.firstOrNull { it.dateEpochDay == today },
      settings = settings
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressUiState())

  fun setRange(range: AnalyticsRange) {
    rangeFlow.value = range
  }

  fun setCustomRange(startEpochDay: Long, endEpochDay: Long) {
    customStartFlow.value = minOf(startEpochDay, endEpochDay)
    customEndFlow.value = maxOf(startEpochDay, endEpochDay)
    rangeFlow.value = AnalyticsRange.CUSTOM
  }

  fun selectExercise(key: String) {
    selectedExerciseKeyFlow.value = key
  }

  fun saveRecoveryCheckIn(
    sleepQuality: Int,
    energyLevel: Int,
    generalFatigue: Int,
    recoveryFeeling: Int,
    hasPainOrDiscomfort: Boolean,
    discomfortArea: String,
    notes: String
  ) {
    viewModelScope.launch {
      repository.saveRecoveryCheckIn(
        dateEpochDay = DateUtil.todayEpochDay(),
        sleepQuality = sleepQuality,
        energyLevel = energyLevel,
        generalFatigue = generalFatigue,
        recoveryFeeling = recoveryFeeling,
        hasPainOrDiscomfort = hasPainOrDiscomfort,
        discomfortArea = discomfortArea,
        notes = notes
      )
    }
  }

  class Factory(private val repository: CalisthenicsRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      ProgressViewModel(repository) as T
  }
}
