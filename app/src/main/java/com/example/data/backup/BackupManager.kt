package com.example.data.backup

import androidx.room.withTransaction
import com.example.data.local.db.CalisthenicsDatabase
import com.example.data.local.entity.CustomEquipmentEntity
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
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.AppLanguage
import com.example.domain.model.ExperienceLevel
import com.example.domain.model.LayoutDirectionMode
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.domain.model.WeekdayReminderConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class UserSettingsBackup(
  val onboardingCompleted: Boolean,
  val languageCode: String,
  val layoutDirectionMode: String,
  val themeMode: String,
  val useMetricUnits: Boolean,
  val trainingExperience: String,
  val defaultRestSeconds: Int,
  val preferredTrainingHour: Int,
  val preferredTrainingMinute: Int,
  val weekStartDayIso: Int,
  val soundEnabled: Boolean,
  val vibrationEnabled: Boolean,
  val remindersEnabled: Boolean,
  val preSessionReminderMinutes: Int,
  val weekdayReminders: List<WeekdayReminderBackup>
)

@JsonClass(generateAdapter = true)
data class WeekdayReminderBackup(
  val dayIso: Int,
  val enabled: Boolean,
  val hour: Int,
  val minute: Int
)

@JsonClass(generateAdapter = true)
data class CalisthenicsBackupPayload(
  val schemaVersion: Int = 2,
  val appIdentifier: String = "CalisthenicsOS",
  val exportedAtMillis: Long = System.currentTimeMillis(),
  val settings: UserSettingsBackup,
  val exercises: List<ExerciseEntity>,
  val variations: List<ExerciseVariationEntity>,
  val programs: List<TrainingProgramEntity>,
  val programVersions: List<ProgramVersionEntity>,
  val workoutTemplates: List<WorkoutTemplateEntity>,
  val workoutTemplateExercises: List<WorkoutTemplateExerciseEntity>,
  val weeklyScheduleSlots: List<WeeklyScheduleSlotEntity>,
  val scheduleExceptions: List<ScheduleExceptionEntity>,
  val workoutSessions: List<WorkoutSessionEntity>,
  val sessionExerciseRecords: List<SessionExerciseRecordEntity>,
  val setRecords: List<SetRecordEntity>,
  val skills: List<SkillProgressionEntity>,
  val skillStages: List<SkillStageEntity>,
  val skillPracticeLogs: List<SkillPracticeLogEntity>,
  val recoveryCheckIns: List<RecoveryCheckInEntity>,
  val equipmentItems: List<CustomEquipmentEntity>
)

data class BackupRestoreSummary(
  val exportedAtMillis: Long,
  val exercisesCount: Int,
  val programsCount: Int,
  val sessionsCount: Int,
  val skillsCount: Int,
  val checkInsCount: Int
)

class BackupManager(
  private val db: CalisthenicsDatabase,
  private val prefs: UserPreferencesRepository
) {
  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val adapter = moshi.adapter(CalisthenicsBackupPayload::class.java).indent("  ")

  suspend fun exportToJson(): String {
    val settings = prefs.getSettingsOnce()
    val payload = CalisthenicsBackupPayload(
      schemaVersion = 2,
      appIdentifier = "CalisthenicsOS",
      exportedAtMillis = System.currentTimeMillis(),
      settings = UserSettingsBackup(
        onboardingCompleted = settings.onboardingCompleted,
        languageCode = settings.language.code,
        layoutDirectionMode = settings.layoutDirectionMode.name,
        themeMode = settings.themeMode.name,
        useMetricUnits = settings.useMetricUnits,
        trainingExperience = settings.trainingExperience.name,
        defaultRestSeconds = settings.defaultRestSeconds,
        preferredTrainingHour = settings.preferredTrainingHour,
        preferredTrainingMinute = settings.preferredTrainingMinute,
        weekStartDayIso = settings.weekStartDay.isoValue,
        soundEnabled = settings.soundEnabled,
        vibrationEnabled = settings.vibrationEnabled,
        remindersEnabled = settings.remindersEnabled,
        preSessionReminderMinutes = settings.preSessionReminderMinutes,
        weekdayReminders = settings.weekdayReminders.map {
          WeekdayReminderBackup(it.dayIso, it.enabled, it.hour, it.minute)
        }
      ),
      exercises = db.exerciseDao().getAllExercisesOnce(),
      variations = db.exerciseDao().getAllVariationsOnce(),
      programs = db.programDao().getAllProgramsOnce(),
      programVersions = db.programDao().getAllVersionsOnce(),
      workoutTemplates = db.programDao().getAllWorkoutTemplatesOnce(),
      workoutTemplateExercises = db.programDao().getAllTemplateExercisesOnce(),
      weeklyScheduleSlots = db.programDao().getAllScheduleSlotsOnce(),
      scheduleExceptions = db.programDao().getAllScheduleExceptionsOnce(),
      workoutSessions = db.sessionDao().getAllSessionsOnce(),
      sessionExerciseRecords = db.sessionDao().getAllSessionExercisesOnce(),
      setRecords = db.sessionDao().getAllSetRecordsOnce(),
      skills = db.skillDao().getAllSkillsOnce(),
      skillStages = db.skillDao().getAllStagesOnce(),
      skillPracticeLogs = db.skillDao().getAllPracticeLogsOnce(),
      recoveryCheckIns = db.recoveryDao().getAllCheckInsOnce(),
      equipmentItems = db.equipmentDao().getAllEquipmentOnce()
    )
    return adapter.toJson(payload)
  }

  fun validateJson(json: String): Result<CalisthenicsBackupPayload> {
    return runCatching {
      val payload = adapter.fromJson(json)
        ?: throw IllegalArgumentException("Empty or unreadable backup payload.")
      require(payload.appIdentifier == "CalisthenicsOS") {
        "Unrecognized backup identifier: ${payload.appIdentifier}"
      }
      require(payload.schemaVersion in 1..2) {
        "Unsupported backup schema version: ${payload.schemaVersion}"
      }
      require(payload.exercises.isNotEmpty() || payload.programs.isNotEmpty() || payload.workoutSessions.isNotEmpty()) {
        "Backup contains no training data."
      }
      payload
    }
  }

  suspend fun restoreFromJson(json: String): Result<BackupRestoreSummary> {
    val validation = validateJson(json)
    val payload = validation.getOrElse { return Result.failure(it) }

    return runCatching {
      db.withTransaction {
        db.sessionDao().clearAllSetRecords()
        db.sessionDao().clearAllSessionExerciseRecords()
        db.sessionDao().clearAllSessions()

        db.programDao().clearAllScheduleExceptions()
        db.programDao().clearAllScheduleSlots()
        db.programDao().clearAllTemplateExercises()
        db.programDao().clearAllWorkoutTemplates()
        db.programDao().clearAllVersions()
        db.programDao().clearAllPrograms()

        db.exerciseDao().clearAllVariations()
        db.exerciseDao().clearAllExercises()

        db.skillDao().clearAllPracticeLogs()
        db.skillDao().clearAllStages()
        db.skillDao().clearAllSkills()

        db.recoveryDao().clearAllCheckIns()
        db.equipmentDao().clearAllEquipment()

        db.exerciseDao().insertExercises(payload.exercises)
        db.exerciseDao().insertVariations(payload.variations)
        db.programDao().insertPrograms(payload.programs)
        db.programDao().insertProgramVersions(payload.programVersions)
        db.programDao().insertWorkoutTemplates(payload.workoutTemplates)
        db.programDao().insertTemplateExercises(payload.workoutTemplateExercises)
        db.programDao().insertScheduleSlots(payload.weeklyScheduleSlots)
        db.programDao().insertScheduleExceptions(payload.scheduleExceptions)
        db.sessionDao().insertSessions(payload.workoutSessions)
        db.sessionDao().insertSessionExerciseRecords(payload.sessionExerciseRecords)
        db.sessionDao().insertSetRecords(payload.setRecords)
        db.skillDao().insertSkills(payload.skills)
        db.skillDao().insertStages(payload.skillStages)
        db.skillDao().insertPracticeLogs(payload.skillPracticeLogs)
        db.recoveryDao().insertCheckIns(payload.recoveryCheckIns)
        db.equipmentDao().insertEquipmentList(payload.equipmentItems)
      }

      val sb = payload.settings
      val restoredSettings = UserSettings(
        onboardingCompleted = sb.onboardingCompleted,
        language = AppLanguage.fromCode(sb.languageCode),
        layoutDirectionMode = runCatching { LayoutDirectionMode.valueOf(sb.layoutDirectionMode) }
          .getOrDefault(LayoutDirectionMode.AUTO),
        themeMode = runCatching { ThemeMode.valueOf(sb.themeMode) }
          .getOrDefault(ThemeMode.DARK),
        useMetricUnits = sb.useMetricUnits,
        trainingExperience = runCatching { ExperienceLevel.valueOf(sb.trainingExperience) }
          .getOrDefault(ExperienceLevel.BEGINNER),
        defaultRestSeconds = sb.defaultRestSeconds.coerceIn(15, 600),
        preferredTrainingHour = sb.preferredTrainingHour.coerceIn(0, 23),
        preferredTrainingMinute = sb.preferredTrainingMinute.coerceIn(0, 59),
        weekStartDay = AppDayOfWeek.fromIso(sb.weekStartDayIso),
        soundEnabled = sb.soundEnabled,
        vibrationEnabled = sb.vibrationEnabled,
        remindersEnabled = sb.remindersEnabled,
        preSessionReminderMinutes = sb.preSessionReminderMinutes.coerceIn(0, 120),
        weekdayReminders = sb.weekdayReminders.map {
          WeekdayReminderConfig(it.dayIso, it.enabled, it.hour.coerceIn(0, 23), it.minute.coerceIn(0, 59))
        },
        activeWorkoutSessionId = payload.workoutSessions
          .firstOrNull { it.status == "IN_PROGRESS" || it.status == "PAUSED" }?.id
      )
      prefs.saveSettings(restoredSettings)
      prefs.markDatabaseSeeded()

      BackupRestoreSummary(
        exportedAtMillis = payload.exportedAtMillis,
        exercisesCount = payload.exercises.size,
        programsCount = payload.programs.size,
        sessionsCount = payload.workoutSessions.size,
        skillsCount = payload.skills.size,
        checkInsCount = payload.recoveryCheckIns.size
      )
    }
  }
}
