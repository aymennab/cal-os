package com.example.ui.viewmodel

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.SetRecordEntity
import com.example.data.repository.CalisthenicsRepository
import com.example.domain.model.SessionExerciseStatus
import com.example.domain.model.SessionStatus
import com.example.domain.model.UserSettings
import com.example.domain.model.WorkoutSessionFull
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RestTimerState(
  val targetSeconds: Int = 90,
  val remainingSeconds: Int = 90,
  val isRunning: Boolean = false,
  val isSuggested: Boolean = false
)

data class WorkoutCompletionSummary(
  val workoutName: String,
  val durationSeconds: Int,
  val exercisesCompleted: Int,
  val setsCompleted: Int,
  val totalReps: Int,
  val skippedExercises: Int,
  val notes: String
)

data class LiveWorkoutUiState(
  val sessionFull: WorkoutSessionFull? = null,
  val currentExerciseIndex: Int = 0,
  val elapsedSessionSeconds: Int = 0,
  val restTimer: RestTimerState = RestTimerState(),
  val allExercises: List<ExerciseEntity> = emptyList(),
  val settings: UserSettings = UserSettings(),
  val completionSummary: WorkoutCompletionSummary? = null,
  val isLoading: Boolean = true
)

class LiveWorkoutViewModel(
  private val repository: CalisthenicsRepository,
  private val appContext: Context
) : ViewModel() {

  private val sessionIdFlow = MutableStateFlow<String?>(null)
  private val sessionFullFlow = MutableStateFlow<WorkoutSessionFull?>(null)
  private val currentIndexFlow = MutableStateFlow(0)
  private val elapsedSecFlow = MutableStateFlow(0)
  private val restTimerFlow = MutableStateFlow(RestTimerState())
  private val summaryFlow = MutableStateFlow<WorkoutCompletionSummary?>(null)

  private var sessionClockJob: Job? = null
  private var restTimerJob: Job? = null

  val uiState: StateFlow<LiveWorkoutUiState> = combine(
    sessionFullFlow,
    currentIndexFlow,
    elapsedSecFlow,
    restTimerFlow,
    repository.allExercisesFlow,
    repository.settingsFlow,
    summaryFlow
  ) { arr ->
    val sessionFull = arr[0] as WorkoutSessionFull?
    val idx = arr[1] as Int
    val elapsed = arr[2] as Int
    val rest = arr[3] as RestTimerState
    @Suppress("UNCHECKED_CAST")
    val exercises = arr[4] as List<ExerciseEntity>
    val settings = arr[5] as UserSettings
    val summary = arr[6] as WorkoutCompletionSummary?

    LiveWorkoutUiState(
      sessionFull = sessionFull,
      currentExerciseIndex = idx.coerceIn(0, (sessionFull?.exercises?.size ?: 1) - 1),
      elapsedSessionSeconds = elapsed,
      restTimer = rest,
      allExercises = exercises.filter { !it.isHidden },
      settings = settings,
      completionSummary = summary,
      isLoading = sessionFull == null && summary == null && sessionIdFlow.value != null
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LiveWorkoutUiState())

  fun loadSession(sessionId: String) {
    if (sessionIdFlow.value == sessionId && sessionFullFlow.value != null) return
    sessionIdFlow.value = sessionId
    summaryFlow.value = null
    viewModelScope.launch {
      refreshSession()
      val full = sessionFullFlow.value ?: return@launch
      val firstPendingIdx = full.exercises.indexOfFirst {
        it.record.status == SessionExerciseStatus.PENDING.name
      }.takeIf { it >= 0 } ?: 0
      currentIndexFlow.value = firstPendingIdx
      val plannedRest = full.exercises.getOrNull(firstPendingIdx)?.record?.plannedRestSec
        ?: uiState.value.settings.defaultRestSeconds
      restTimerFlow.value = RestTimerState(targetSeconds = plannedRest, remainingSeconds = plannedRest)
      startSessionClockLoop()
    }
  }

  private suspend fun refreshSession() {
    val id = sessionIdFlow.value ?: return
    val full = repository.getSessionFull(id)
    sessionFullFlow.value = full
    if (full != null) {
      updateElapsedSnapshot(full)
    }
  }

  private fun updateElapsedSnapshot(full: WorkoutSessionFull) {
    val s = full.session
    val totalMs = if (s.status == SessionStatus.IN_PROGRESS.name && s.lastResumedAtMillis != null) {
      s.elapsedPausedMillis + (System.currentTimeMillis() - s.lastResumedAtMillis).coerceAtLeast(0L)
    } else {
      s.elapsedPausedMillis
    }
    elapsedSecFlow.value = (totalMs / 1000L).toInt()
  }

  private fun startSessionClockLoop() {
    sessionClockJob?.cancel()
    sessionClockJob = viewModelScope.launch {
      while (true) {
        val full = sessionFullFlow.value
        if (full != null) {
          updateElapsedSnapshot(full)
        }
        delay(1000L)
      }
    }
  }

  fun selectExerciseIndex(index: Int) {
    val full = sessionFullFlow.value ?: return
    if (index in full.exercises.indices) {
      currentIndexFlow.value = index
      val plannedRest = full.exercises[index].record.plannedRestSec
      if (!restTimerFlow.value.isRunning) {
        restTimerFlow.value = RestTimerState(targetSeconds = plannedRest, remainingSeconds = plannedRest)
      }
    }
  }

  fun logSet(
    recordId: String,
    targetReps: Int,
    actualReps: Int,
    actualDurationSec: Int?,
    isAssisted: Boolean,
    assistanceNotes: String,
    autoSuggestRestSec: Int
  ) {
    viewModelScope.launch {
      val usedRest = (restTimerFlow.value.targetSeconds - restTimerFlow.value.remainingSeconds).coerceAtLeast(0)
      repository.logSet(
        sessionExerciseRecordId = recordId,
        targetReps = targetReps,
        actualReps = actualReps,
        actualDurationSec = actualDurationSec,
        isAssisted = isAssisted,
        assistanceNotes = assistanceNotes,
        restUsedSec = usedRest
      )
      refreshSession()
      // Automatically suggest / start rest timer after completing a set
      startRestTimer(autoSuggestRestSec, suggested = true)
    }
  }

  fun updateLoggedSet(setRecord: SetRecordEntity) {
    viewModelScope.launch {
      repository.updateSetRecord(setRecord)
      refreshSession()
    }
  }

  fun deleteLoggedSet(setId: String) {
    viewModelScope.launch {
      repository.deleteSetRecord(setId)
      refreshSession()
    }
  }

  fun addExtraTargetSet(recordId: String, currentPlannedSets: Int, difficulty: Int?, notes: String, isAssisted: Boolean) {
    viewModelScope.launch {
      repository.updateSessionExerciseMeta(
        recordId = recordId,
        difficultyRating = difficulty,
        notes = notes,
        isAssisted = isAssisted,
        plannedSets = currentPlannedSets + 1
      )
      refreshSession()
    }
  }

  fun updateExerciseMeta(recordId: String, difficulty: Int?, notes: String, isAssisted: Boolean) {
    viewModelScope.launch {
      repository.updateSessionExerciseMeta(recordId, difficulty, notes, isAssisted)
      refreshSession()
    }
  }

  fun skipExercise(recordId: String) {
    viewModelScope.launch {
      repository.skipSessionExercise(recordId)
      refreshSession()
      val full = sessionFullFlow.value ?: return@launch
      val nextIdx = full.exercises.indexOfFirst { it.record.status == SessionExerciseStatus.PENDING.name }
      if (nextIdx >= 0) currentIndexFlow.value = nextIdx
    }
  }

  fun unskipExercise(recordId: String) {
    viewModelScope.launch {
      repository.unskipSessionExercise(recordId)
      refreshSession()
    }
  }

  fun replaceExercise(recordId: String, newExercise: ExerciseEntity) {
    viewModelScope.launch {
      repository.replaceSessionExercise(recordId, newExercise)
      refreshSession()
    }
  }

  fun addExerciseToSession(exercise: ExerciseEntity) {
    val sessionId = sessionIdFlow.value ?: return
    viewModelScope.launch {
      repository.addExtraExerciseToSession(sessionId, exercise)
      refreshSession()
      val count = sessionFullFlow.value?.exercises?.size ?: 1
      currentIndexFlow.value = (count - 1).coerceAtLeast(0)
    }
  }

  // --- Rest Timer ---

  fun startRestTimer(seconds: Int, suggested: Boolean = false) {
    val safeSec = seconds.coerceIn(5, 600)
    restTimerJob?.cancel()
    restTimerFlow.value = RestTimerState(
      targetSeconds = safeSec,
      remainingSeconds = safeSec,
      isRunning = true,
      isSuggested = suggested
    )
    launchRestTicker()
  }

  fun pauseRestTimer() {
    restTimerJob?.cancel()
    restTimerFlow.value = restTimerFlow.value.copy(isRunning = false)
  }

  fun resumeRestTimer() {
    if (restTimerFlow.value.remainingSeconds <= 0) return
    restTimerFlow.value = restTimerFlow.value.copy(isRunning = true)
    launchRestTicker()
  }

  fun resetRestTimer(targetSec: Int = restTimerFlow.value.targetSeconds) {
    restTimerJob?.cancel()
    restTimerFlow.value = RestTimerState(
      targetSeconds = targetSec,
      remainingSeconds = targetSec,
      isRunning = false,
      isSuggested = false
    )
  }

  fun adjustRestTimer(deltaSeconds: Int) {
    val cur = restTimerFlow.value
    val nextRem = (cur.remainingSeconds + deltaSeconds).coerceIn(5, 600)
    val nextTarget = maxOf(cur.targetSeconds, nextRem)
    restTimerFlow.value = cur.copy(targetSeconds = nextTarget, remainingSeconds = nextRem)
  }

  private fun launchRestTicker() {
    restTimerJob?.cancel()
    restTimerJob = viewModelScope.launch {
      while (restTimerFlow.value.remainingSeconds > 0 && restTimerFlow.value.isRunning) {
        delay(1000L)
        val cur = restTimerFlow.value
        if (!cur.isRunning) break
        val next = (cur.remainingSeconds - 1).coerceAtLeast(0)
        restTimerFlow.value = cur.copy(remainingSeconds = next, isRunning = next > 0)
        if (next == 0) {
          triggerRestFinishedFeedback()
          break
        }
      }
    }
  }

  private fun triggerRestFinishedFeedback() {
    val settings = uiState.value.settings
    if (settings.vibrationEnabled) {
      runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
          vm?.defaultVibrator
        } else {
          @Suppress("DEPRECATION")
          appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator != null && vibrator.hasVibrator()) {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(300L, VibrationEffect.DEFAULT_AMPLITUDE))
          } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(300L)
          }
        }
      }
    }
    if (settings.soundEnabled) {
      runCatching {
        val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
      }
    }
  }

  // --- Session Lifecycle ---

  fun pauseSession() {
    val id = sessionIdFlow.value ?: return
    viewModelScope.launch {
      repository.pauseSession(id)
      refreshSession()
    }
  }

  fun resumeSession() {
    val id = sessionIdFlow.value ?: return
    viewModelScope.launch {
      repository.resumeSession(id)
      refreshSession()
    }
  }

  fun finishSession(sessionNotes: String) {
    val id = sessionIdFlow.value ?: return
    restTimerJob?.cancel()
    sessionClockJob?.cancel()
    viewModelScope.launch {
      repository.finishSession(id, sessionNotes)
      val finished = repository.getSessionFull(id)
      if (finished != null) {
        val completedEx = finished.exercises.count { it.record.status == SessionExerciseStatus.COMPLETED.name }
        val skippedEx = finished.exercises.count { it.record.status == SessionExerciseStatus.SKIPPED.name }
        val allSets = finished.exercises.flatMap { it.sets }.filter { it.isCompleted }
        val totalReps = allSets.sumOf { it.actualReps }
        summaryFlow.value = WorkoutCompletionSummary(
          workoutName = finished.session.workoutName,
          durationSeconds = (finished.session.elapsedPausedMillis / 1000L).toInt(),
          exercisesCompleted = completedEx,
          setsCompleted = allSets.size,
          totalReps = totalReps,
          skippedExercises = skippedEx,
          notes = finished.session.notes
        )
      }
      sessionFullFlow.value = null
    }
  }

  fun cancelSession(onCancelled: () -> Unit) {
    val id = sessionIdFlow.value ?: return
    restTimerJob?.cancel()
    sessionClockJob?.cancel()
    viewModelScope.launch {
      repository.cancelSession(id)
      sessionFullFlow.value = null
      sessionIdFlow.value = null
      onCancelled()
    }
  }

  fun dismissSummary(onDone: () -> Unit) {
    summaryFlow.value = null
    sessionIdFlow.value = null
    onDone()
  }

  override fun onCleared() {
    super.onCleared()
    sessionClockJob?.cancel()
    restTimerJob?.cancel()
  }

  class Factory(
    private val repository: CalisthenicsRepository,
    private val appContext: Context
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      LiveWorkoutViewModel(repository, appContext) as T
  }
}
