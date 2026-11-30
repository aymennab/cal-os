package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.local.db.CalisthenicsDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.CalisthenicsRepository
import com.example.domain.analytics.AnalyticsEngine
import com.example.domain.model.AnalyticsRange
import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.AppLanguage
import com.example.domain.model.DayStatus
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.ExerciseType
import com.example.domain.model.MovementPattern
import com.example.domain.model.MuscleCategory
import com.example.domain.model.ScheduleSlotType
import com.example.domain.model.SessionStatus
import com.example.domain.model.WorkoutSectionType
import com.example.domain.util.DateUtil
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CalisthenicsOsVerificationTest {

  private lateinit var context: Context
  private lateinit var db: CalisthenicsDatabase
  private lateinit var prefs: UserPreferencesRepository
  private lateinit var backupManager: BackupManager
  private lateinit var repo: CalisthenicsRepository

  @Before
  fun setup() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, CalisthenicsDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    prefs = UserPreferencesRepository(context)
    backupManager = BackupManager(db, prefs)
    repo = CalisthenicsRepository(db, prefs, backupManager)
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `criteria 1 to 6 program builder, templates, exercises, weekly schedule, and one-time Tuesday to Wednesday reschedule`() = runTest {
    repo.ensureSeededIfNeeded()

    // 1. Create a new training program
    val customProgId = repo.createProgram(
      name = "Hypertrophy Calisthenics",
      description = "Custom progression",
      trainingFocus = "Upper/Lower",
      startDateEpochDay = DateUtil.todayEpochDay(),
      endDateEpochDay = null,
      notes = "Test notes",
      activateImmediately = true
    )
    assertEquals(customProgId, db.programDao().getActiveProgramOnce()?.id)

    // 2. Create, rename, duplicate, reorder, delete workout templates
    val w1 = repo.createWorkoutTemplate(customProgId, "Push A")
    val w2 = repo.createWorkoutTemplate(customProgId, "Pull A")
    repo.renameWorkoutTemplate(w1, "Push Prime")
    val w1Copy = repo.duplicateWorkoutTemplate(w1, "Copy")
    assertNotNull(w1Copy)
    repo.reorderWorkouts(customProgId, listOf(w2, w1, w1Copy!!))
    assertEquals(w2, db.programDao().getWorkoutsForProgramOnce(customProgId).first().id)
    repo.deleteWorkoutTemplate(w1Copy)
    assertEquals(2, db.programDao().getWorkoutsForProgramOnce(customProgId).size)

    // 3 & 4. Add, remove, replace, reorder exercises & change sets/reps/rest
    val exercises = db.exerciseDao().getAllExercisesOnce()
    val pushUps = exercises.first { it.id == "ex_push_ups" }
    val pike = exercises.first { it.id == "ex_pike_push_ups" }
    val dips = exercises.first { it.id == "ex_dips" }

    repo.addExerciseToWorkout(w1, pushUps, WorkoutSectionType.MAIN, sets = 4, repsMin = 10, repsMax = 15, durationSec = null, restSec = 75)
    repo.addExerciseToWorkout(w1, pike, WorkoutSectionType.MAIN, sets = 3, repsMin = 6, repsMax = 10, durationSec = null, restSec = 90)
    var items = db.programDao().getTemplateExercisesOnce(w1)
    assertEquals(2, items.size)

    repo.moveWorkoutExercise(w1, items[1].id, moveUp = true)
    items = db.programDao().getTemplateExercisesOnce(w1)
    assertEquals("ex_pike_push_ups", items[0].exerciseId)

    repo.replaceExerciseInWorkout(items[0].id, dips)
    items = db.programDao().getTemplateExercisesOnce(w1)
    assertEquals("ex_dips", items[0].exerciseId)

    repo.updateWorkoutTemplateExercise(items[0].copy(targetSets = 5, targetRepsMax = 12, restSeconds = 120))
    items = db.programDao().getTemplateExercisesOnce(w1)
    assertEquals(5, items[0].targetSets)
    assertEquals(120, items[0].restSeconds)

    repo.removeExerciseFromWorkout(items[1].id)
    assertEquals(1, db.programDao().getTemplateExercisesOnce(w1).size)

    // 5. Weekly schedule
    repo.updateWeeklySlot(customProgId, AppDayOfWeek.TUESDAY, ScheduleSlotType.WORKOUT, w1)
    repo.updateWeeklySlot(customProgId, AppDayOfWeek.WEDNESDAY, ScheduleSlotType.OPTIONAL_REPLACEMENT, null)

    // 6. Reschedule Tuesday's workout to Wednesday without altering weekly template or duplicating sessions
    val tuesdayDay = DateUtil.toEpochDay(2026, 12, 1) // 2026-12-01 is Tuesday
    val wednesdayDay = tuesdayDay + 1
    assertEquals(AppDayOfWeek.TUESDAY, DateUtil.dayOfWeekFromEpochDay(tuesdayDay))
    repo.rescheduleWorkoutOneTime(customProgId, tuesdayDay, wednesdayDay, w1)

    val prog = db.programDao().getProgramById(customProgId)!!
    val slots = db.programDao().getScheduleSlotsForProgramOnce(customProgId)
    val exceptions = db.programDao().getScheduleExceptionsForProgramOnce(customProgId)
    val workoutsMap = db.programDao().getWorkoutsForProgramOnce(customProgId).associateBy { it.id }

    // Weekly template remains Tuesday -> WORKOUT
    assertEquals(
      ScheduleSlotType.WORKOUT.name,
      slots.first { it.dayOfWeekIso == AppDayOfWeek.TUESDAY.isoValue }.slotType
    )

    val tueOverview = AnalyticsEngine.resolveDayOverview(tuesdayDay, tuesdayDay, prog, slots, exceptions, workoutsMap, emptyList())
    val wedOverview = AnalyticsEngine.resolveDayOverview(wednesdayDay, tuesdayDay, prog, slots, exceptions, workoutsMap, emptyList())
    assertEquals(DayStatus.RESCHEDULED, tueOverview.status)
    assertNull(tueOverview.workoutTemplateId)
    assertEquals(DayStatus.RESCHEDULED, wedOverview.status)
    assertEquals(w1, wedOverview.workoutTemplateId)
  }

  @Test
  fun `criteria 7 to 11 & 20 live session pause, restart recovery, completion, program version immutability, and exercise deletion safety`() = runTest {
    repo.ensureSeededIfNeeded()
    val activeProg = db.programDao().getActiveProgramOnce()!!
    val upperA = db.programDao().getWorkoutsForProgramOnce(activeProg.id).first { it.name == "Upper A" }

    // 8 & 9. Start, log a set, pause, and recover unfinished session across simulated restart
    val sessionId = repo.startWorkoutSessionFromTemplate(upperA.id)
    val fullBefore = repo.getSessionFull(sessionId)!!
    val firstExRecord = fullBefore.exercises.first { it.record.originalExerciseId == "ex_pull_ups" }.record
    repo.logSet(firstExRecord.id, targetReps = 8, actualReps = 7, actualDurationSec = null, isAssisted = false, assistanceNotes = "", restUsedSec = 90)
    repo.pauseSession(sessionId)

    // Simulate restart by creating fresh repository/preferences reading same context & db
    val restartedPrefs = UserPreferencesRepository(context)
    val restartedRepo = CalisthenicsRepository(db, restartedPrefs, BackupManager(db, restartedPrefs))
    val recoveredId = restartedRepo.settingsFlow.first().activeWorkoutSessionId
    assertEquals(sessionId, restartedRepo.activeSessionFlow.first()?.id)
    assertEquals(sessionId, recoveredId)
    assertEquals(SessionStatus.PAUSED.name, restartedRepo.getSessionFull(sessionId)?.session?.status)

    // Resume and complete workout (7)
    restartedRepo.resumeSession(sessionId)
    restartedRepo.finishSession(sessionId, "Solid pull session")
    assertNull(restartedPrefs.getSettingsOnce().activeWorkoutSessionId)
    val completedSession = restartedRepo.getSessionFull(sessionId)!!
    assertEquals(SessionStatus.COMPLETED.name, completedSession.session.status)
    assertEquals(1, completedSession.session.programVersionNumber)

    // 10. Correct historical session while preserving original date
    val originalDate = completedSession.session.dateEpochDay
    val setToFix = completedSession.exercises.first { it.sets.isNotEmpty() }.sets.first()
    restartedRepo.correctHistoricalSession(sessionId, listOf(setToFix.copy(actualReps = 8)), "Updated notes", "Typo fix")
    val corrected = restartedRepo.getSessionFull(sessionId)!!
    assertEquals(originalDate, corrected.session.dateEpochDay)
    assertTrue(corrected.session.wasCorrected)
    assertEquals(8, corrected.exercises.first { it.sets.isNotEmpty() }.sets.first().actualReps)

    // 11. Change program without altering historical sessions
    val wteToModify = db.programDao().getTemplateExercisesOnce(upperA.id).first { it.exerciseId == "ex_pull_ups" }
    restartedRepo.updateWorkoutTemplateExercise(wteToModify.copy(targetSets = 6, targetRepsMax = 20))
    val updatedProg = db.programDao().getProgramById(activeProg.id)!!
    assertTrue(updatedProg.currentVersionNumber > 1)
    assertEquals(1, restartedRepo.getSessionFull(sessionId)!!.session.programVersionNumber)

    // 20. Deleting current exercise from library does NOT erase historical records
    restartedRepo.deleteExercise("ex_pull_ups")
    assertNull(db.exerciseDao().getExerciseById("ex_pull_ups"))
    val historyAfterDelete = restartedRepo.getSessionFull(sessionId)!!
    val histEx = historyAfterDelete.exercises.firstOrNull { it.record.originalExerciseId == "ex_pull_ups" }
    assertNotNull(histEx)
    assertEquals("Pull-ups", histEx!!.record.exerciseNameSnapshot)
    assertEquals(8, histEx.sets.first().actualReps)
  }

  @Test
  fun `criteria 12 to 18 analytics, skills, recovery, notifications, backup restore, and Arabic RTL default`() = runTest {
    repo.ensureSeededIfNeeded()
    val today = DateUtil.todayEpochDay()

    // Arabic default
    assertEquals(AppLanguage.ARABIC, prefs.getSettingsOnce().language)

    // 12. Analytics & Progression Assistant
    val pullUps = db.exerciseDao().getExerciseById("ex_pull_ups")!!
    repo.logManualHistoricalWorkout("Upper A", today - 5, listOf(pullUps to listOf(6, 6, 6)), "S1")
    repo.logManualHistoricalWorkout("Upper A", today - 1, listOf(pullUps to listOf(7, 7, 7)), "S2")

    val allSessions = db.sessionDao().getAllSessionsOnce()
    val allExRecs = db.sessionDao().getAllSessionExercisesOnce()
    val allSets = db.sessionDao().getAllSetRecordsOnce()
    val exMap = db.exerciseDao().getAllExercisesOnce().associateBy { it.id }

    val (start30, end30) = AnalyticsEngine.dateBoundsForRange(AnalyticsRange.LAST_30_DAYS, today, null, null, allSessions)
    val exAnalytics = AnalyticsEngine.computeExerciseAnalytics(start30, end30, allSessions, allExRecs, allSets, exMap)
    val pullSummary = exAnalytics.first { it.exerciseKey == "ex_pull_ups" }
    assertEquals(39, pullSummary.totalHistoricalReps)
    assertEquals(7, pullSummary.bestUnassistedRepsInSet)

    val suggestions = AnalyticsEngine.computeProgressionSuggestions(today, allSessions, allExRecs, allSets, exMap)
    assertTrue(suggestions.any { it.exerciseId == "ex_pull_ups" })

    // 13. Skills
    val customSkillId = repo.createSkill("Muscle-up", "ماسل أب", "1 strict bar muscle-up", "No chicken wing", null, listOf("Explosive Pull-ups", "Transition"))
    repo.logSkillPractice(customSkillId, null, 240, 4, "Good bar height")
    assertTrue(db.skillDao().getAllSkillsOnce().any { it.id == customSkillId })
    assertEquals(1, db.skillDao().getAllPracticeLogsOnce().count { it.skillId == customSkillId })

    // 14. Recovery check-in
    repo.saveRecoveryCheckIn(today, sleepQuality = 4, energyLevel = 3, generalFatigue = 3, recoveryFeeling = 4, hasPainOrDiscomfort = true, discomfortArea = "Left shoulder", notes = "Stop overhead")
    val checkIn = db.recoveryDao().getCheckInForDate(today)
    assertNotNull(checkIn)
    assertTrue(checkIn!!.hasPainOrDiscomfort)

    // 15. Local Notification scheduling helper
    val nextTrigger = ReminderScheduler.nextTriggerMillis(targetDayIso = 7, hour = 14, minute = 0)
    assertTrue(nextTrigger > System.currentTimeMillis())

    // 16. Backup export, wipe/reset, and JSON restore + invalid JSON rejection
    val exportedJson = repo.exportBackupJson()
    assertTrue(exportedJson.contains("CalisthenicsOS"))
    val badResult = repo.restoreBackupJson("{ invalid json }")
    assertTrue(badResult.isFailure)

    repo.resetUserData()
    assertFalse(db.skillDao().getAllSkillsOnce().any { it.id == customSkillId })

    val restoreResult = repo.restoreBackupJson(exportedJson)
    assertTrue(restoreResult.isSuccess)
    assertTrue(db.skillDao().getAllSkillsOnce().any { it.id == customSkillId })
    assertNotNull(db.recoveryDao().getCheckInForDate(today))
  }

  @Test
  fun `criteria 19 database migration 1 to 2 preserves existing programs and adds trainingFocus`() {
    val dbName = "migration_test_v1_v2.db"
    val dbFile: File = context.getDatabasePath(dbName)
    if (dbFile.exists()) dbFile.delete()
    dbFile.parentFile?.mkdirs()

    // First initialize all 16 tables via Room, then downgrade training_programs to v1 schema (without trainingFocus) and user_version = 1
    val initialDb = Room.databaseBuilder(context, CalisthenicsDatabase::class.java, dbName)
      .allowMainThreadQueries()
      .build()
    initialDb.openHelper.writableDatabase.close()
    initialDb.close()

    val sqliteDb = SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READWRITE)
    sqliteDb.execSQL("DROP TABLE IF EXISTS `training_programs`")
    sqliteDb.execSQL(
      """
      CREATE TABLE `training_programs` (
        `id` TEXT NOT NULL,
        `name` TEXT NOT NULL,
        `description` TEXT NOT NULL,
        `startDateEpochDay` INTEGER NOT NULL,
        `endDateEpochDay` INTEGER,
        `isActive` INTEGER NOT NULL,
        `notes` TEXT NOT NULL,
        `currentVersionNumber` INTEGER NOT NULL,
        `createdAt` INTEGER NOT NULL,
        `updatedAt` INTEGER NOT NULL,
        PRIMARY KEY(`id`)
      )
      """.trimIndent()
    )
    sqliteDb.execSQL(
      """
      INSERT INTO training_programs (id, name, description, startDateEpochDay, endDateEpochDay, isActive, notes, currentVersionNumber, createdAt, updatedAt)
      VALUES ('prog_v1', 'Legacy Split', 'From v1', 20000, NULL, 1, 'Keep me', 2, 1000, 1000)
      """.trimIndent()
    )
    sqliteDb.version = 1
    sqliteDb.close()

    // Open with Room at version 2 using MIGRATION_1_2
    val migrated = Room.databaseBuilder(context, CalisthenicsDatabase::class.java, dbName)
      .addMigrations(CalisthenicsDatabase.MIGRATION_1_2)
      .allowMainThreadQueries()
      .build()

    val openDb = migrated.openHelper.writableDatabase
    val cursor = openDb.query("SELECT id, name, trainingFocus FROM training_programs WHERE id = 'prog_v1'")
    assertTrue(cursor.moveToFirst())
    assertEquals("Legacy Split", cursor.getString(1))
    assertEquals("Balanced Calisthenics", cursor.getString(2))
    cursor.close()
    migrated.close()
    dbFile.delete()
  }
}
