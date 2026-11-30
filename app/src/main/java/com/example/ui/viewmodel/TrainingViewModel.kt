package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.SetRecordEntity
import com.example.data.local.entity.TrainingProgramEntity
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.local.entity.WorkoutTemplateExerciseEntity
import com.example.data.repository.CalisthenicsRepository
import com.example.domain.analytics.AnalyticsEngine
import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.AppLanguage
import com.example.domain.model.DayOverview
import com.example.domain.model.ProgramFullDetail
import com.example.domain.model.ScheduleSlotType
import com.example.domain.model.SessionStatus
import com.example.domain.model.UserSettings
import com.example.domain.model.WorkoutSectionType
import com.example.domain.model.WorkoutSessionFull
import com.example.domain.util.DateUtil
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HistoryTimeFilter {
  DAILY,
  WEEKLY,
  MONTHLY
}

data class TrainingUiState(
  val programs: List<TrainingProgramEntity> = emptyList(),
  val selectedProgramDetail: ProgramFullDetail? = null,
  val allExercises: List<ExerciseEntity> = emptyList(),
  val calendarYear: Int = DateUtil.fromEpochDay(DateUtil.todayEpochDay()).year,
  val calendarMonth: Int = DateUtil.fromEpochDay(DateUtil.todayEpochDay()).month,
  val selectedDateEpochDay: Long = DateUtil.todayEpochDay(),
  val monthDays: List<DayOverview> = emptyList(),
  val selectedDateOverview: DayOverview? = null,
  val selectedDateSessions: List<WorkoutSessionEntity> = emptyList(),
  val historySessions: List<WorkoutSessionEntity> = emptyList(),
  val historyFilter: HistoryTimeFilter = HistoryTimeFilter.MONTHLY,
  val historySearchQuery: String = "",
  val inspectedSessionDetail: WorkoutSessionFull? = null,
  val settings: UserSettings = UserSettings()
)

class TrainingViewModel(
  private val repository: CalisthenicsRepository
) : ViewModel() {

  private val selectedProgramIdFlow = MutableStateFlow<String?>(null)
  private val calendarYearMonthFlow = MutableStateFlow(
    DateUtil.fromEpochDay(DateUtil.todayEpochDay()).let { it.year to it.month }
  )
  private val selectedDateFlow = MutableStateFlow(DateUtil.todayEpochDay())
  private val historyFilterFlow = MutableStateFlow(HistoryTimeFilter.MONTHLY)
  private val historyQueryFlow = MutableStateFlow("")
  private val inspectedSessionFlow = MutableStateFlow<WorkoutSessionFull?>(null)

  @OptIn(ExperimentalCoroutinesApi::class)
  private val selectedProgramDetailFlow = combine(
    selectedProgramIdFlow,
    repository.activeProgramFlow
  ) { chosenId, active ->
    chosenId ?: active?.id
  }.flatMapLatest { id ->
    if (id == null) flowOf(null) else repository.observeProgramFullDetail(id)
  }

  val uiState: StateFlow<TrainingUiState> = combine(
    repository.allProgramsFlow,
    selectedProgramDetailFlow,
    repository.allExercisesFlow,
    calendarYearMonthFlow,
    selectedDateFlow,
    repository.allSessionsFlow,
    repository.allSessionExercisesFlow,
    historyFilterFlow,
    historyQueryFlow,
    inspectedSessionFlow,
    repository.settingsFlow
  ) { arr ->
    @Suppress("UNCHECKED_CAST")
    val programs = arr[0] as List<TrainingProgramEntity>
    val detail = arr[1] as ProgramFullDetail?
    @Suppress("UNCHECKED_CAST")
    val exercises = arr[2] as List<ExerciseEntity>
    @Suppress("UNCHECKED_CAST")
    val ym = arr[3] as Pair<Int, Int>
    val selectedDate = arr[4] as Long
    @Suppress("UNCHECKED_CAST")
    val allSessions = arr[5] as List<WorkoutSessionEntity>
    @Suppress("UNCHECKED_CAST")
    val allSessionExercises = arr[6] as List<com.example.data.local.entity.SessionExerciseRecordEntity>
    val hFilter = arr[7] as HistoryTimeFilter
    val hQuery = arr[8] as String
    val inspected = arr[9] as WorkoutSessionFull?
    val settings = arr[10] as UserSettings

    val today = DateUtil.todayEpochDay()
    val completedSessions = allSessions.filter { it.status == SessionStatus.COMPLETED.name }
    val slots = detail?.scheduleSlots.orEmpty()
    val exceptions = detail?.exceptions.orEmpty()
    val workoutsById = detail?.workouts?.associate { it.template.id to it.template }.orEmpty()

    val daysCount = DateUtil.daysInMonth(ym.first, ym.second)
    val firstDay = DateUtil.toEpochDay(ym.first, ym.second, 1)
    val monthDays = (0 until daysCount).map { offset ->
      AnalyticsEngine.resolveDayOverview(
        epochDay = firstDay + offset,
        todayEpochDay = today,
        activeProgram = detail?.program,
        slots = slots,
        exceptions = exceptions,
        workoutsById = workoutsById,
        completedSessions = completedSessions,
        language = settings.language
      )
    }

    val selectedOverview = AnalyticsEngine.resolveDayOverview(
      epochDay = selectedDate,
      todayEpochDay = today,
      activeProgram = detail?.program,
      slots = slots,
      exceptions = exceptions,
      workoutsById = workoutsById,
      completedSessions = completedSessions,
      language = settings.language
    )

    val daySessions = completedSessions.filter { it.dateEpochDay == selectedDate }

    val minDate = when (hFilter) {
      HistoryTimeFilter.DAILY -> selectedDate
      HistoryTimeFilter.WEEKLY -> today - 6
      HistoryTimeFilter.MONTHLY -> today - 29
    }
    val maxDate = if (hFilter == HistoryTimeFilter.DAILY) selectedDate else today
    val exBySession = allSessionExercises.groupBy { it.sessionId }
    val q = hQuery.trim().lowercase()
    val filteredHistory = completedSessions.filter { sess ->
      val inRange = sess.dateEpochDay in minDate..maxDate
      val matches = if (q.isBlank()) true else {
        sess.workoutName.lowercase().contains(q) ||
          sess.programNameSnapshot.lowercase().contains(q) ||
          exBySession[sess.id].orEmpty().any {
            it.exerciseNameSnapshot.lowercase().contains(q) ||
              it.exerciseNameArSnapshot.lowercase().contains(q)
          }
      }
      inRange && matches
    }

    TrainingUiState(
      programs = programs,
      selectedProgramDetail = detail,
      allExercises = exercises.filter { !it.isHidden },
      calendarYear = ym.first,
      calendarMonth = ym.second,
      selectedDateEpochDay = selectedDate,
      monthDays = monthDays,
      selectedDateOverview = selectedOverview,
      selectedDateSessions = daySessions,
      historySessions = filteredHistory,
      historyFilter = hFilter,
      historySearchQuery = hQuery,
      inspectedSessionDetail = inspected,
      settings = settings
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TrainingUiState())

  fun selectProgram(programId: String) {
    selectedProgramIdFlow.value = programId
  }

  fun activateProgram(programId: String) {
    viewModelScope.launch { repository.setActiveProgram(programId) }
  }

  fun createProgram(name: String, desc: String, focus: String, notes: String, activate: Boolean) {
    viewModelScope.launch {
      val id = repository.createProgram(
        name = name,
        description = desc,
        trainingFocus = focus,
        startDateEpochDay = DateUtil.todayEpochDay(),
        endDateEpochDay = null,
        notes = notes,
        activateImmediately = activate
      )
      selectedProgramIdFlow.value = id
    }
  }

  fun updateProgramDetails(programId: String, name: String, desc: String, focus: String, notes: String) {
    viewModelScope.launch {
      val existing = uiState.value.programs.firstOrNull { it.id == programId } ?: return@launch
      repository.updateProgramDetails(
        programId = programId,
        name = name,
        description = desc,
        trainingFocus = focus,
        startDateEpochDay = existing.startDateEpochDay,
        endDateEpochDay = existing.endDateEpochDay,
        notes = notes
      )
    }
  }

  fun createWorkout(programId: String, name: String, desc: String) {
    viewModelScope.launch { repository.createWorkoutTemplate(programId, name, desc) }
  }

  fun renameWorkout(templateId: String, newName: String) {
    viewModelScope.launch { repository.renameWorkoutTemplate(templateId, newName) }
  }

  fun duplicateWorkout(templateId: String, suffix: String) {
    viewModelScope.launch { repository.duplicateWorkoutTemplate(templateId, suffix) }
  }

  fun deleteWorkout(templateId: String) {
    viewModelScope.launch { repository.deleteWorkoutTemplate(templateId) }
  }

  fun moveWorkoutOrder(programId: String, orderedIds: List<String>) {
    viewModelScope.launch { repository.reorderWorkouts(programId, orderedIds) }
  }

  fun addExerciseToWorkout(
    templateId: String,
    exercise: ExerciseEntity,
    section: WorkoutSectionType,
    sets: Int,
    repsMin: Int,
    repsMax: Int,
    durationSec: Int?,
    restSec: Int
  ) {
    viewModelScope.launch {
      repository.addExerciseToWorkout(templateId, exercise, section, sets, repsMin, repsMax, durationSec, restSec)
    }
  }

  fun replaceExerciseInWorkout(templateExerciseId: String, newExercise: ExerciseEntity) {
    viewModelScope.launch { repository.replaceExerciseInWorkout(templateExerciseId, newExercise) }
  }

  fun updateTemplateExercise(item: WorkoutTemplateExerciseEntity) {
    viewModelScope.launch { repository.updateWorkoutTemplateExercise(item) }
  }

  fun removeExerciseFromWorkout(templateExerciseId: String) {
    viewModelScope.launch { repository.removeExerciseFromWorkout(templateExerciseId) }
  }

  fun moveWorkoutExercise(templateId: String, templateExerciseId: String, moveUp: Boolean) {
    viewModelScope.launch { repository.moveWorkoutExercise(templateId, templateExerciseId, moveUp) }
  }

  fun updateWeeklySlot(
    programId: String,
    day: AppDayOfWeek,
    slotType: ScheduleSlotType,
    workoutTemplateId: String?
  ) {
    viewModelScope.launch { repository.updateWeeklySlot(programId, day, slotType, workoutTemplateId) }
  }

  fun changeCalendarMonth(delta: Int) {
    val (y, m) = calendarYearMonthFlow.value
    calendarYearMonthFlow.value = DateUtil.addMonths(y, m, delta)
  }

  fun selectDate(epochDay: Long) {
    selectedDateFlow.value = epochDay
  }

  fun rescheduleDate(programId: String, sourceEpochDay: Long, targetEpochDay: Long, workoutTemplateId: String) {
    viewModelScope.launch {
      repository.rescheduleWorkoutOneTime(programId, sourceEpochDay, targetEpochDay, workoutTemplateId)
    }
  }

  fun setDateRestOverride(programId: String, dateEpochDay: Long) {
    viewModelScope.launch { repository.setDateRestOverride(programId, dateEpochDay) }
  }

  fun scheduleOneTimeWorkout(programId: String, dateEpochDay: Long, workoutTemplateId: String) {
    viewModelScope.launch { repository.addOneTimeWorkoutException(programId, dateEpochDay, workoutTemplateId) }
  }

  fun clearDateException(programId: String, dateEpochDay: Long) {
    viewModelScope.launch { repository.clearDateException(programId, dateEpochDay) }
  }

  fun startWorkoutOnDate(templateId: String, dateEpochDay: Long, isUnscheduled: Boolean, onStarted: (String) -> Unit) {
    viewModelScope.launch {
      val id = repository.startWorkoutSessionFromTemplate(templateId, dateEpochDay, isUnscheduled)
      onStarted(id)
    }
  }

  fun logManualUnscheduledWorkout(
    workoutName: String,
    dateEpochDay: Long,
    exercisesWithReps: List<Pair<ExerciseEntity, List<Int>>>,
    notes: String
  ) {
    viewModelScope.launch {
      repository.logManualHistoricalWorkout(workoutName, dateEpochDay, exercisesWithReps, notes)
    }
  }

  fun setHistoryFilter(filter: HistoryTimeFilter) {
    historyFilterFlow.value = filter
  }

  fun setHistorySearch(query: String) {
    historyQueryFlow.value = query
  }

  fun inspectSession(sessionId: String) {
    viewModelScope.launch {
      inspectedSessionFlow.value = repository.getSessionFull(sessionId)
    }
  }

  fun closeInspectedSession() {
    inspectedSessionFlow.value = null
  }

  fun correctHistoricalSession(
    sessionId: String,
    updatedSets: List<SetRecordEntity>,
    updatedNotes: String,
    reason: String
  ) {
    viewModelScope.launch {
      repository.correctHistoricalSession(sessionId, updatedSets, updatedNotes, reason)
      inspectedSessionFlow.value = repository.getSessionFull(sessionId)
    }
  }

  class Factory(private val repository: CalisthenicsRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      TrainingViewModel(repository) as T
  }
}
