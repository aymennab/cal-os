package com.example.domain.model

import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.ExerciseVariationEntity
import com.example.data.local.entity.ProgramVersionEntity
import com.example.data.local.entity.RecoveryCheckInEntity
import com.example.data.local.entity.ScheduleExceptionEntity
import com.example.data.local.entity.SessionExerciseRecordEntity
import com.example.data.local.entity.SetRecordEntity
import com.example.data.local.entity.SkillPracticeLogEntity
import com.example.data.local.entity.SkillProgressionEntity
import com.example.data.local.entity.SkillStageEntity
import com.example.data.local.entity.TrainingProgramEntity
import com.example.data.local.entity.WeeklyScheduleSlotEntity
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.local.entity.WorkoutTemplateEntity
import com.example.data.local.entity.WorkoutTemplateExerciseEntity

data class WeekdayReminderConfig(
  val dayIso: Int,
  val enabled: Boolean = true,
  val hour: Int = 14,
  val minute: Int = 0
)

data class UserSettings(
  val onboardingCompleted: Boolean = false,
  val language: AppLanguage = AppLanguage.ARABIC,
  val layoutDirectionMode: LayoutDirectionMode = LayoutDirectionMode.AUTO,
  val themeMode: ThemeMode = ThemeMode.DARK,
  val useMetricUnits: Boolean = true,
  val trainingExperience: ExperienceLevel = ExperienceLevel.BEGINNER,
  val defaultRestSeconds: Int = 90,
  val preferredTrainingHour: Int = 14,
  val preferredTrainingMinute: Int = 0,
  val weekStartDay: AppDayOfWeek = AppDayOfWeek.SUNDAY,
  val soundEnabled: Boolean = true,
  val vibrationEnabled: Boolean = true,
  val remindersEnabled: Boolean = true,
  val preSessionReminderMinutes: Int = 15,
  val weekdayReminders: List<WeekdayReminderConfig> =
    AppDayOfWeek.entries.map { WeekdayReminderConfig(it.isoValue, enabled = true, hour = 14, minute = 0) },
  val activeWorkoutSessionId: String? = null
)

data class DayOverview(
  val epochDay: Long,
  val dayOfWeek: AppDayOfWeek,
  val status: DayStatus,
  val workoutName: String? = null,
  val workoutTemplateId: String? = null,
  val completedSessionId: String? = null,
  val isOptionalDay: Boolean = false,
  val rescheduledNote: String? = null
)

data class WorkoutExerciseDetail(
  val templateExercise: WorkoutTemplateExerciseEntity,
  val exercise: ExerciseEntity?
)

data class WorkoutTemplateWithExercises(
  val template: WorkoutTemplateEntity,
  val exercises: List<WorkoutExerciseDetail>
)

data class ProgramFullDetail(
  val program: TrainingProgramEntity,
  val workouts: List<WorkoutTemplateWithExercises>,
  val scheduleSlots: List<WeeklyScheduleSlotEntity>,
  val exceptions: List<ScheduleExceptionEntity>,
  val versions: List<ProgramVersionEntity>
)

data class SessionExerciseWithSets(
  val record: SessionExerciseRecordEntity,
  val sets: List<SetRecordEntity>,
  val previousPerformanceText: String? = null
)

data class WorkoutSessionFull(
  val session: WorkoutSessionEntity,
  val exercises: List<SessionExerciseWithSets>
)

data class ExerciseDetailFull(
  val exercise: ExerciseEntity,
  val variations: List<ExerciseVariationEntity>,
  val alternatives: List<ExerciseEntity>,
  val easierVariations: List<ExerciseEntity>,
  val harderVariations: List<ExerciseEntity>
)

data class SkillFull(
  val skill: SkillProgressionEntity,
  val stages: List<SkillStageEntity>,
  val practiceLogs: List<SkillPracticeLogEntity>,
  val linkedExercise: ExerciseEntity?
)

data class ConsistencyAnalytics(
  val totalCompletedDays: Int,
  val totalCompletedWorkouts: Int,
  val trainingDaysThisWeek: Int,
  val trainingDaysThisMonth: Int,
  val weeklyConsistencyPercent: Int,
  val monthlyConsistencyPercent: Int,
  val restDaysCount: Int,
  val missedScheduledCount: Int,
  val frequencyBuckets: List<FrequencyBucket>
)

data class FrequencyBucket(
  val label: String,
  val completedWorkouts: Int,
  val scheduledWorkouts: Int
)

data class ExercisePerformancePoint(
  val dateEpochDay: Long,
  val totalReps: Int,
  val totalDurationSec: Int,
  val setsCompleted: Int,
  val bestSetReps: Int,
  val bestSetDurationSec: Int,
  val isAssisted: Boolean,
  val exerciseVariationLabel: String
)

data class ExerciseAnalyticsSummary(
  val exerciseKey: String,
  val exerciseNameEn: String,
  val exerciseNameAr: String,
  val totalHistoricalReps: Int,
  val totalSetsCompleted: Int,
  val totalDurationSec: Int,
  val sessionCount: Int,
  val bestUnassistedRepsInSet: Int?,
  val bestAssistedRepsInSet: Int?,
  val bestDurationInSetSec: Int?,
  val points: List<ExercisePerformancePoint>,
  val latestComparisonTextEn: String?,
  val latestComparisonTextAr: String?
)

enum class ProgressionInsightType {
  IMPROVED,
  UNCHANGED,
  NOT_TRAINED_RECENTLY,
  FIRST_RECORDED
}

data class ProgressionSuggestion(
  val exerciseId: String?,
  val exerciseNameEn: String,
  val exerciseNameAr: String,
  val insightType: ProgressionInsightType,
  val messageEn: String,
  val messageAr: String,
  val optionalReviewHintEn: String,
  val optionalReviewHintAr: String
)

data class RecoveryTrendPoint(
  val checkIn: RecoveryCheckInEntity,
  val hadCompletedWorkout: Boolean,
  val workoutNames: List<String>
)
