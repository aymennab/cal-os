package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity(tableName = "exercises")
data class ExerciseEntity(
  @PrimaryKey val id: String,
  val nameEn: String,
  val nameAr: String,
  val primaryMuscle: String, // MuscleCategory.name
  val secondaryMusclesCsv: String,
  val equipmentCsv: String,
  val difficulty: String, // DifficultyLevel.name
  val movementCategory: String, // MovementPattern.name
  val exerciseType: String, // ExerciseType.name
  val instructionsEn: String,
  val instructionsAr: String,
  val commonMistakesEn: String,
  val commonMistakesAr: String,
  val safetyNotesEn: String,
  val safetyNotesAr: String,
  val alternativeIdsCsv: String = "",
  val easierIdsCsv: String = "",
  val harderIdsCsv: String = "",
  val personalNotes: String = "",
  val isCustom: Boolean = false,
  val isFavorite: Boolean = false,
  val isHidden: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "exercise_variations",
  indices = [Index("baseExerciseId")]
)
data class ExerciseVariationEntity(
  @PrimaryKey val id: String,
  val baseExerciseId: String,
  val nameEn: String,
  val nameAr: String,
  val variationType: String, // VariationType.name
  val difficultyDelta: Int = 0, // -1 easier, 0 alt, +1 harder
  val descriptionEn: String,
  val descriptionAr: String
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "training_programs")
data class TrainingProgramEntity(
  @PrimaryKey val id: String,
  val name: String,
  val description: String = "",
  val startDateEpochDay: Long,
  val endDateEpochDay: Long? = null,
  val isActive: Boolean = false,
  val notes: String = "",
  val currentVersionNumber: Int = 1,
  val trainingFocus: String = "Balanced Calisthenics",
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "program_versions",
  indices = [Index("programId")]
)
data class ProgramVersionEntity(
  @PrimaryKey val id: String,
  val programId: String,
  val versionNumber: Int,
  val snapshotJson: String,
  val changeSummary: String,
  val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "workout_templates",
  indices = [Index("programId")]
)
data class WorkoutTemplateEntity(
  @PrimaryKey val id: String,
  val programId: String,
  val name: String,
  val description: String = "",
  val orderIndex: Int = 0,
  val notes: String = "",
  val estimatedDurationMin: Int = 45,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "workout_template_exercises",
  indices = [Index("workoutTemplateId"), Index("exerciseId")]
)
data class WorkoutTemplateExerciseEntity(
  @PrimaryKey val id: String,
  val workoutTemplateId: String,
  val exerciseId: String,
  val exerciseNameSnapshot: String,
  val sectionType: String, // WorkoutSectionType.name
  val orderIndex: Int,
  val targetSets: Int = 3,
  val targetRepsMin: Int = 8,
  val targetRepsMax: Int = 12,
  val targetDurationSec: Int? = null,
  val restSeconds: Int = 90,
  val isAssisted: Boolean = false,
  val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "weekly_schedule_slots",
  indices = [Index("programId")]
)
data class WeeklyScheduleSlotEntity(
  @PrimaryKey val id: String,
  val programId: String,
  val dayOfWeekIso: Int, // 1=Mon .. 7=Sun
  val slotType: String, // ScheduleSlotType.name
  val workoutTemplateId: String? = null,
  val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "schedule_exceptions",
  indices = [Index("programId"), Index("dateEpochDay")]
)
data class ScheduleExceptionEntity(
  @PrimaryKey val id: String,
  val programId: String,
  val dateEpochDay: Long,
  val exceptionType: String, // ScheduleExceptionType.name
  val workoutTemplateId: String? = null,
  val linkedDateEpochDay: Long? = null,
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "workout_sessions",
  indices = [Index("dateEpochDay"), Index("status")]
)
data class WorkoutSessionEntity(
  @PrimaryKey val id: String,
  val programId: String? = null,
  val programNameSnapshot: String,
  val programVersionNumber: Int = 1,
  val workoutTemplateId: String? = null,
  val workoutName: String,
  val dateEpochDay: Long,
  val startTimeMillis: Long,
  val finishTimeMillis: Long? = null,
  val status: String, // SessionStatus.name
  val elapsedPausedMillis: Long = 0L,
  val lastResumedAtMillis: Long? = null,
  val isUnscheduled: Boolean = false,
  val notes: String = "",
  val wasCorrected: Boolean = false,
  val correctionNotes: String = "",
  val lastCorrectedAt: Long? = null
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "session_exercise_records",
  indices = [Index("sessionId"), Index("originalExerciseId")]
)
data class SessionExerciseRecordEntity(
  @PrimaryKey val id: String,
  val sessionId: String,
  val originalExerciseId: String? = null,
  val exerciseNameSnapshot: String,
  val exerciseNameArSnapshot: String,
  val sectionType: String, // WorkoutSectionType.name
  val orderIndex: Int,
  val plannedSets: Int,
  val plannedRepsMin: Int,
  val plannedRepsMax: Int,
  val plannedDurationSec: Int? = null,
  val plannedRestSec: Int = 90,
  val difficultyRating: Int? = null, // 1..5
  val status: String, // SessionExerciseStatus.name
  val isAssisted: Boolean = false,
  val notes: String = "",
  val replacedFromExerciseName: String? = null
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "set_records",
  indices = [Index("sessionExerciseRecordId")]
)
data class SetRecordEntity(
  @PrimaryKey val id: String,
  val sessionExerciseRecordId: String,
  val setNumber: Int,
  val targetReps: Int,
  val actualReps: Int,
  val actualDurationSec: Int? = null,
  val isAssisted: Boolean = false,
  val assistanceNotes: String = "",
  val restUsedSec: Int = 0,
  val completedAtMillis: Long = System.currentTimeMillis(),
  val isCompleted: Boolean = true
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "skill_progressions")
data class SkillProgressionEntity(
  @PrimaryKey val id: String,
  val nameEn: String,
  val nameAr: String,
  val linkedExerciseId: String? = null,
  val currentStageIndex: Int = 0,
  val personalGoal: String = "",
  val completionCriteria: String = "",
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "skill_stages",
  indices = [Index("skillId")]
)
data class SkillStageEntity(
  @PrimaryKey val id: String,
  val skillId: String,
  val stageOrder: Int,
  val titleEn: String,
  val titleAr: String,
  val prerequisiteNoteEn: String = "",
  val prerequisiteNoteAr: String = "",
  val isCustom: Boolean = false,
  val isCompleted: Boolean = false,
  val completedAtMillis: Long? = null
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "skill_practice_logs",
  indices = [Index("skillId"), Index("dateEpochDay")]
)
data class SkillPracticeLogEntity(
  @PrimaryKey val id: String,
  val skillId: String,
  val stageId: String? = null,
  val dateEpochDay: Long,
  val durationSec: Int = 0,
  val qualityRating: Int = 3, // 1..5
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(
  tableName = "recovery_check_ins",
  indices = [Index("dateEpochDay")]
)
data class RecoveryCheckInEntity(
  @PrimaryKey val id: String,
  val dateEpochDay: Long,
  val sleepQuality: Int, // 1..5
  val energyLevel: Int, // 1..5
  val generalFatigue: Int, // 1..5 (1 = low fatigue, 5 = high fatigue)
  val recoveryFeeling: Int, // 1..5
  val hasPainOrDiscomfort: Boolean = false,
  val discomfortArea: String = "",
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "equipment_items")
data class CustomEquipmentEntity(
  @PrimaryKey val id: String,
  val key: String,
  val nameEn: String,
  val nameAr: String,
  val isAvailable: Boolean = false,
  val isBuiltIn: Boolean = true
)
