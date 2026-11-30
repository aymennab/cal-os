package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.backup.BackupManager
import com.example.data.backup.BackupRestoreSummary
import com.example.data.local.db.CalisthenicsDatabase
import com.example.data.local.db.DatabaseSeeder
import com.example.data.local.db.ProgramSnapshotPayload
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
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.ExerciseDetailFull
import com.example.domain.model.ExerciseType
import com.example.domain.model.MovementPattern
import com.example.domain.model.MuscleCategory
import com.example.domain.model.ProgramFullDetail
import com.example.domain.model.ScheduleExceptionType
import com.example.domain.model.ScheduleSlotType
import com.example.domain.model.SessionExerciseStatus
import com.example.domain.model.SessionExerciseWithSets
import com.example.domain.model.SessionStatus
import com.example.domain.model.SkillFull
import com.example.domain.model.UserSettings
import com.example.domain.model.WorkoutExerciseDetail
import com.example.domain.model.WorkoutSectionType
import com.example.domain.model.WorkoutSessionFull
import com.example.domain.model.WorkoutTemplateWithExercises
import com.example.domain.util.DateUtil
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

class CalisthenicsRepository(
  private val db: CalisthenicsDatabase,
  private val prefs: UserPreferencesRepository,
  private val backupManager: BackupManager
) {
  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val snapshotAdapter = moshi.adapter(ProgramSnapshotPayload::class.java)

  val settingsFlow: Flow<UserSettings> = prefs.settingsFlow
  val allExercisesFlow: Flow<List<ExerciseEntity>> = db.exerciseDao().observeAllExercises()
  val allVariationsFlow: Flow<List<ExerciseVariationEntity>> = db.exerciseDao().observeAllVariations()
  val allProgramsFlow: Flow<List<TrainingProgramEntity>> = db.programDao().observeAllPrograms()
  val activeProgramFlow: Flow<TrainingProgramEntity?> = db.programDao().observeActiveProgram()
  val allSessionsFlow: Flow<List<WorkoutSessionEntity>> = db.sessionDao().observeAllSessions()
  val activeSessionFlow: Flow<WorkoutSessionEntity?> = db.sessionDao().observeActiveSession()
  val allSessionExercisesFlow: Flow<List<SessionExerciseRecordEntity>> = db.sessionDao().observeAllSessionExercises()
  val allSetRecordsFlow: Flow<List<SetRecordEntity>> = db.sessionDao().observeAllSetRecords()
  val allEquipmentFlow: Flow<List<CustomEquipmentEntity>> = db.equipmentDao().observeAllEquipment()
  val allCheckInsFlow: Flow<List<RecoveryCheckInEntity>> = db.recoveryDao().observeAllCheckIns()

  val allSkillsFullFlow: Flow<List<SkillFull>> = combine(
    db.skillDao().observeAllSkills(),
    db.skillDao().observeAllStages(),
    db.skillDao().observeAllPracticeLogs(),
    allExercisesFlow
  ) { skills, stages, logs, exercises ->
    val exMap = exercises.associateBy { it.id }
    val stagesBySkill = stages.groupBy { it.skillId }
    val logsBySkill = logs.groupBy { it.skillId }
    skills.map { skill ->
      SkillFull(
        skill = skill,
        stages = stagesBySkill[skill.id].orEmpty().sortedBy { it.stageOrder },
        practiceLogs = logsBySkill[skill.id].orEmpty().sortedByDescending { it.dateEpochDay },
        linkedExercise = skill.linkedExerciseId?.let { exMap[it] }
      )
    }
  }

  fun observeProgramFullDetail(programId: String): Flow<ProgramFullDetail?> {
    return combine(
      db.programDao().observeAllPrograms(),
      db.programDao().observeWorkoutsForProgram(programId),
      db.programDao().observeAllTemplateExercises(),
      db.programDao().observeScheduleSlotsForProgram(programId),
      db.programDao().observeScheduleExceptionsForProgram(programId),
      db.programDao().observeVersionsForProgram(programId),
      allExercisesFlow
    ) { arr ->
      @Suppress("UNCHECKED_CAST")
      val programs = arr[0] as List<TrainingProgramEntity>
      @Suppress("UNCHECKED_CAST")
      val workouts = arr[1] as List<WorkoutTemplateEntity>
      @Suppress("UNCHECKED_CAST")
      val allTemplateExercises = arr[2] as List<WorkoutTemplateExerciseEntity>
      @Suppress("UNCHECKED_CAST")
      val slots = arr[3] as List<WeeklyScheduleSlotEntity>
      @Suppress("UNCHECKED_CAST")
      val exceptions = arr[4] as List<ScheduleExceptionEntity>
      @Suppress("UNCHECKED_CAST")
      val versions = arr[5] as List<ProgramVersionEntity>
      @Suppress("UNCHECKED_CAST")
      val exercises = arr[6] as List<ExerciseEntity>

      val program = programs.firstOrNull { it.id == programId } ?: return@combine null
      val exMap = exercises.associateBy { it.id }
      val workoutDetails = workouts.sortedBy { it.orderIndex }.map { wt ->
        val wtExercises = allTemplateExercises
          .filter { it.workoutTemplateId == wt.id }
          .sortedBy { it.orderIndex }
          .map { wte -> WorkoutExerciseDetail(wte, exMap[wte.exerciseId]) }
        WorkoutTemplateWithExercises(wt, wtExercises)
      }
      ProgramFullDetail(
        program = program,
        workouts = workoutDetails,
        scheduleSlots = slots.sortedBy { it.dayOfWeekIso },
        exceptions = exceptions,
        versions = versions.sortedByDescending { it.versionNumber }
      )
    }
  }

  fun observeActiveProgramFullDetail(): Flow<ProgramFullDetail?> {
    return combine(
      activeProgramFlow,
      allExercisesFlow,
      db.programDao().observeAllTemplateExercises()
    ) { active, exercises, allTemplateExercises ->
      if (active == null) null else Triple(active, exercises, allTemplateExercises)
    }.let { flow ->
      combine(
        flow,
        db.programDao().observeAllPrograms()
      ) { triple, _ ->
        triple
      }
    }.let { flow ->
      kotlinx.coroutines.flow.flow {
        flow.collect { triple ->
          if (triple == null) {
            emit(null)
          } else {
            val (active, exercises, allTemplateExercises) = triple
            val exMap = exercises.associateBy { it.id }
            val workouts = db.programDao().getWorkoutsForProgramOnce(active.id)
              .sortedBy { it.orderIndex }
              .map { wt ->
                val list = allTemplateExercises
                  .filter { it.workoutTemplateId == wt.id }
                  .sortedBy { it.orderIndex }
                  .map { WorkoutExerciseDetail(it, exMap[it.exerciseId]) }
                WorkoutTemplateWithExercises(wt, list)
              }
            val slots = db.programDao().getScheduleSlotsForProgramOnce(active.id)
            val exceptions = db.programDao().getScheduleExceptionsForProgramOnce(active.id)
            val versions = db.programDao().getAllVersionsOnce().filter { it.programId == active.id }
            emit(ProgramFullDetail(active, workouts, slots, exceptions, versions))
          }
        }
      }
    }
  }

  suspend fun ensureSeededIfNeeded() {
    val alreadySeeded = prefs.isDatabaseSeeded()
    val hasExercises = db.exerciseDao().getAllExercisesOnce().isNotEmpty()
    val hasPrograms = db.programDao().getAllProgramsOnce().isNotEmpty()
    if (alreadySeeded && hasExercises && hasPrograms) return

    db.withTransaction {
      if (db.exerciseDao().getAllExercisesOnce().isEmpty()) {
        db.exerciseDao().insertExercises(DatabaseSeeder.defaultExercises())
        db.exerciseDao().insertVariations(DatabaseSeeder.defaultVariations())
      }
      if (db.equipmentDao().getAllEquipmentOnce().isEmpty()) {
        db.equipmentDao().insertEquipmentList(DatabaseSeeder.defaultEquipment())
      }
      if (db.skillDao().getAllSkillsOnce().isEmpty()) {
        val (skills, stages) = DatabaseSeeder.defaultSkills()
        db.skillDao().insertSkills(skills)
        db.skillDao().insertStages(stages)
      }
      if (db.programDao().getAllProgramsOnce().isEmpty()) {
        val seed = DatabaseSeeder.defaultProgramSeed()
        db.programDao().insertProgram(seed.program)
        db.programDao().insertWorkoutTemplates(seed.workouts)
        db.programDao().insertTemplateExercises(seed.workoutExercises)
        db.programDao().insertScheduleSlots(seed.scheduleSlots)
        db.programDao().insertProgramVersion(seed.initialVersion)
      }
    }
    prefs.markDatabaseSeeded()
  }

  // --- Settings & Onboarding ---

  suspend fun updateSettings(transform: (UserSettings) -> UserSettings) =
    prefs.updateSettings(transform)

  suspend fun completeOnboarding(
    language: AppLanguage,
    experience: com.example.domain.model.ExperienceLevel,
    availableEquipmentIds: Set<String>,
    preferredDaysIso: Set<Int>,
    preferredHour: Int,
    preferredMinute: Int
  ) {
    val equipment = db.equipmentDao().getAllEquipmentOnce()
    for (item in equipment) {
      db.equipmentDao().setAvailability(item.id, item.id in availableEquipmentIds || item.key == "NONE")
    }

    val activeProgram = db.programDao().getActiveProgramOnce()
    if (activeProgram != null && preferredDaysIso.isNotEmpty()) {
      val workouts = db.programDao().getWorkoutsForProgramOnce(activeProgram.id).sortedBy { it.orderIndex }
      if (workouts.isNotEmpty()) {
        val sortedDays = preferredDaysIso.sorted()
        val existingSlots = db.programDao().getScheduleSlotsForProgramOnce(activeProgram.id)
        val updatedSlots = AppDayOfWeek.entries.mapIndexed { _, day ->
          val existing = existingSlots.firstOrNull { it.dayOfWeekIso == day.isoValue }
          val id = existing?.id ?: "slot_${activeProgram.id}_${day.isoValue}"
          val dayIndexInSelected = sortedDays.indexOf(day.isoValue)
          if (dayIndexInSelected >= 0) {
            val wt = workouts[dayIndexInSelected % workouts.size]
            WeeklyScheduleSlotEntity(id, activeProgram.id, day.isoValue, ScheduleSlotType.WORKOUT.name, wt.id, "")
          } else {
            WeeklyScheduleSlotEntity(id, activeProgram.id, day.isoValue, ScheduleSlotType.REST.name, null, "")
          }
        }
        db.programDao().insertScheduleSlots(updatedSlots)
        recordProgramVersion(activeProgram.id, "Initial onboarding schedule configured")
      }
    }

    prefs.updateSettings { current ->
      current.copy(
        onboardingCompleted = true,
        language = language,
        trainingExperience = experience,
        preferredTrainingHour = preferredHour,
        preferredTrainingMinute = preferredMinute,
        weekdayReminders = current.weekdayReminders.map {
          it.copy(
            enabled = it.dayIso in preferredDaysIso,
            hour = preferredHour,
            minute = preferredMinute
          )
        }
      )
    }
  }

  // --- Program Builder & Versioning ---

  suspend fun createProgram(
    name: String,
    description: String,
    trainingFocus: String,
    startDateEpochDay: Long,
    endDateEpochDay: Long?,
    notes: String,
    activateImmediately: Boolean
  ): String {
    val id = "prog_${UUID.randomUUID().toString().take(8)}"
    val program = TrainingProgramEntity(
      id = id,
      name = name.trim(),
      description = description.trim(),
      startDateEpochDay = startDateEpochDay,
      endDateEpochDay = endDateEpochDay,
      isActive = activateImmediately,
      notes = notes.trim(),
      currentVersionNumber = 1,
      trainingFocus = trainingFocus.trim().ifBlank { "Custom Calisthenics" }
    )
    db.withTransaction {
      if (activateImmediately) {
        val all = db.programDao().getAllProgramsOnce()
        for (p in all) {
          if (p.isActive) db.programDao().updateProgram(p.copy(isActive = false))
        }
      }
      db.programDao().insertProgram(program)
      val defaultSlots = AppDayOfWeek.entries.map { day ->
        WeeklyScheduleSlotEntity(
          id = "slot_${id}_${day.isoValue}",
          programId = id,
          dayOfWeekIso = day.isoValue,
          slotType = ScheduleSlotType.REST.name,
          workoutTemplateId = null
        )
      }
      db.programDao().insertScheduleSlots(defaultSlots)
    }
    recordProgramVersion(id, "Created program '$name'", incrementVersion = false)
    return id
  }

  suspend fun updateProgramDetails(
    programId: String,
    name: String,
    description: String,
    trainingFocus: String,
    startDateEpochDay: Long,
    endDateEpochDay: Long?,
    notes: String
  ) {
    val existing = db.programDao().getProgramById(programId) ?: return
    val updated = existing.copy(
      name = name.trim(),
      description = description.trim(),
      trainingFocus = trainingFocus.trim().ifBlank { existing.trainingFocus },
      startDateEpochDay = startDateEpochDay,
      endDateEpochDay = endDateEpochDay,
      notes = notes.trim(),
      updatedAt = System.currentTimeMillis()
    )
    db.programDao().updateProgram(updated)
    recordProgramVersion(programId, "Updated program metadata")
  }

  suspend fun setActiveProgram(programId: String) {
    db.programDao().setActiveProgram(programId)
  }

  suspend fun createWorkoutTemplate(programId: String, name: String, description: String = ""): String {
    val existing = db.programDao().getWorkoutsForProgramOnce(programId)
    val id = "wt_${UUID.randomUUID().toString().take(8)}"
    val template = WorkoutTemplateEntity(
      id = id,
      programId = programId,
      name = name.trim(),
      description = description.trim(),
      orderIndex = existing.size
    )
    db.programDao().insertWorkoutTemplate(template)
    recordProgramVersion(programId, "Added workout '${template.name}'")
    return id
  }

  suspend fun renameWorkoutTemplate(templateId: String, newName: String, newNotes: String? = null) {
    val existing = db.programDao().getWorkoutTemplateById(templateId) ?: return
    db.programDao().updateWorkoutTemplate(
      existing.copy(
        name = newName.trim(),
        notes = newNotes ?: existing.notes,
        updatedAt = System.currentTimeMillis()
      )
    )
    recordProgramVersion(existing.programId, "Renamed workout to '${newName.trim()}'")
  }

  suspend fun duplicateWorkoutTemplate(templateId: String, suffix: String = "Copy"): String? {
    val original = db.programDao().getWorkoutTemplateById(templateId) ?: return null
    val existingWorkouts = db.programDao().getWorkoutsForProgramOnce(original.programId)
    val newId = "wt_${UUID.randomUUID().toString().take(8)}"
    val newTemplate = original.copy(
      id = newId,
      name = "${original.name} ($suffix)",
      orderIndex = existingWorkouts.size,
      createdAt = System.currentTimeMillis(),
      updatedAt = System.currentTimeMillis()
    )
    val originalExercises = db.programDao().getTemplateExercisesOnce(templateId)
    val copiedExercises = originalExercises.map {
      it.copy(
        id = "wte_${UUID.randomUUID().toString().take(8)}",
        workoutTemplateId = newId
      )
    }
    db.withTransaction {
      db.programDao().insertWorkoutTemplate(newTemplate)
      db.programDao().insertTemplateExercises(copiedExercises)
    }
    recordProgramVersion(original.programId, "Duplicated workout '${original.name}'")
    return newId
  }

  suspend fun deleteWorkoutTemplate(templateId: String) {
    val existing = db.programDao().getWorkoutTemplateById(templateId) ?: return
    db.withTransaction {
      db.programDao().deleteTemplateExercisesByTemplateId(templateId)
      db.programDao().deleteWorkoutTemplateById(templateId)
      val slots = db.programDao().getScheduleSlotsForProgramOnce(existing.programId)
      val cleanedSlots = slots.map { slot ->
        if (slot.workoutTemplateId == templateId) {
          slot.copy(slotType = ScheduleSlotType.REST.name, workoutTemplateId = null)
        } else slot
      }
      db.programDao().insertScheduleSlots(cleanedSlots)
    }
    recordProgramVersion(existing.programId, "Deleted workout '${existing.name}'")
  }

  suspend fun reorderWorkouts(programId: String, orderedTemplateIds: List<String>) {
    val existing = db.programDao().getWorkoutsForProgramOnce(programId).associateBy { it.id }
    val updated = orderedTemplateIds.mapIndexedNotNull { idx, id ->
      existing[id]?.copy(orderIndex = idx, updatedAt = System.currentTimeMillis())
    }
    if (updated.isNotEmpty()) {
      db.programDao().insertWorkoutTemplates(updated)
      recordProgramVersion(programId, "Reordered workouts")
    }
  }

  suspend fun addExerciseToWorkout(
    workoutTemplateId: String,
    exercise: ExerciseEntity,
    section: WorkoutSectionType = WorkoutSectionType.MAIN,
    sets: Int = 3,
    repsMin: Int = 8,
    repsMax: Int = 12,
    durationSec: Int? = if (exercise.exerciseType == ExerciseType.DURATION.name) 30 else null,
    restSec: Int = 90
  ) {
    val template = db.programDao().getWorkoutTemplateById(workoutTemplateId) ?: return
    val current = db.programDao().getTemplateExercisesOnce(workoutTemplateId)
    val item = WorkoutTemplateExerciseEntity(
      id = "wte_${UUID.randomUUID().toString().take(8)}",
      workoutTemplateId = workoutTemplateId,
      exerciseId = exercise.id,
      exerciseNameSnapshot = exercise.nameEn,
      sectionType = section.name,
      orderIndex = current.size,
      targetSets = sets,
      targetRepsMin = repsMin,
      targetRepsMax = repsMax,
      targetDurationSec = durationSec,
      restSeconds = restSec,
      isAssisted = exercise.exerciseType == ExerciseType.ASSISTED.name
    )
    db.programDao().insertTemplateExercise(item)
    recordProgramVersion(template.programId, "Added '${exercise.nameEn}' to '${template.name}'")
  }

  suspend fun replaceExerciseInWorkout(templateExerciseId: String, newExercise: ExerciseEntity) {
    val all = db.programDao().getAllTemplateExercisesOnce()
    val current = all.firstOrNull { it.id == templateExerciseId } ?: return
    val template = db.programDao().getWorkoutTemplateById(current.workoutTemplateId) ?: return
    val updated = current.copy(
      exerciseId = newExercise.id,
      exerciseNameSnapshot = newExercise.nameEn,
      targetDurationSec = if (newExercise.exerciseType == ExerciseType.DURATION.name) {
        current.targetDurationSec ?: 30
      } else null,
      isAssisted = newExercise.exerciseType == ExerciseType.ASSISTED.name
    )
    db.programDao().updateTemplateExercise(updated)
    recordProgramVersion(template.programId, "Replaced '${current.exerciseNameSnapshot}' with '${newExercise.nameEn}'")
  }

  suspend fun updateWorkoutTemplateExercise(updated: WorkoutTemplateExerciseEntity) {
    val template = db.programDao().getWorkoutTemplateById(updated.workoutTemplateId) ?: return
    db.programDao().updateTemplateExercise(updated)
    recordProgramVersion(template.programId, "Updated targets for '${updated.exerciseNameSnapshot}'")
  }

  suspend fun removeExerciseFromWorkout(templateExerciseId: String) {
    val current = db.programDao().getAllTemplateExercisesOnce().firstOrNull { it.id == templateExerciseId } ?: return
    val template = db.programDao().getWorkoutTemplateById(current.workoutTemplateId) ?: return
    db.programDao().deleteTemplateExerciseById(templateExerciseId)
    val remaining = db.programDao().getTemplateExercisesOnce(current.workoutTemplateId)
      .sortedBy { it.orderIndex }
      .mapIndexed { idx, item -> item.copy(orderIndex = idx) }
    db.programDao().insertTemplateExercises(remaining)
    recordProgramVersion(template.programId, "Removed '${current.exerciseNameSnapshot}' from '${template.name}'")
  }

  suspend fun moveWorkoutExercise(workoutTemplateId: String, templateExerciseId: String, moveUp: Boolean) {
    val list = db.programDao().getTemplateExercisesOnce(workoutTemplateId).sortedBy { it.orderIndex }.toMutableList()
    val index = list.indexOfFirst { it.id == templateExerciseId }
    if (index < 0) return
    val target = if (moveUp) index - 1 else index + 1
    if (target !in list.indices) return
    val item = list.removeAt(index)
    list.add(target, item)
    val reindexed = list.mapIndexed { idx, it -> it.copy(orderIndex = idx) }
    db.programDao().insertTemplateExercises(reindexed)
    val template = db.programDao().getWorkoutTemplateById(workoutTemplateId)
    if (template != null) {
      recordProgramVersion(template.programId, "Reordered exercises in '${template.name}'")
    }
  }

  suspend fun updateWeeklySlot(
    programId: String,
    dayOfWeek: AppDayOfWeek,
    slotType: ScheduleSlotType,
    workoutTemplateId: String?,
    notes: String = ""
  ) {
    val existing = db.programDao().getScheduleSlotsForProgramOnce(programId)
      .firstOrNull { it.dayOfWeekIso == dayOfWeek.isoValue }
    val slot = WeeklyScheduleSlotEntity(
      id = existing?.id ?: "slot_${programId}_${dayOfWeek.isoValue}",
      programId = programId,
      dayOfWeekIso = dayOfWeek.isoValue,
      slotType = slotType.name,
      workoutTemplateId = if (slotType == ScheduleSlotType.WORKOUT) workoutTemplateId else null,
      notes = notes
    )
    db.programDao().insertScheduleSlot(slot)
    recordProgramVersion(programId, "Updated weekly schedule for ${dayOfWeek.name}")
  }

  /**
   * Moves a workout on [sourceEpochDay] to [targetEpochDay] as a one-time schedule exception.
   * Preserves the weekly template untouched and avoids creating duplicate scheduled workouts.
   */
  suspend fun rescheduleWorkoutOneTime(
    programId: String,
    sourceEpochDay: Long,
    targetEpochDay: Long,
    workoutTemplateId: String,
    notes: String = ""
  ) {
    if (sourceEpochDay == targetEpochDay) return
    db.withTransaction {
      // Remove conflicting exceptions on targetEpochDay so we never duplicate sessions
      db.programDao().deleteExceptionsForDate(programId, targetEpochDay)
      db.programDao().deleteExceptionsForDate(programId, sourceEpochDay)

      val fromEx = ScheduleExceptionEntity(
        id = "ex_${UUID.randomUUID().toString().take(8)}",
        programId = programId,
        dateEpochDay = sourceEpochDay,
        exceptionType = ScheduleExceptionType.RESCHEDULED_FROM.name,
        workoutTemplateId = null,
        linkedDateEpochDay = targetEpochDay,
        notes = notes
      )
      val toEx = ScheduleExceptionEntity(
        id = "ex_${UUID.randomUUID().toString().take(8)}",
        programId = programId,
        dateEpochDay = targetEpochDay,
        exceptionType = ScheduleExceptionType.RESCHEDULED_TO.name,
        workoutTemplateId = workoutTemplateId,
        linkedDateEpochDay = sourceEpochDay,
        notes = notes
      )
      db.programDao().insertScheduleExceptions(listOf(fromEx, toEx))
    }
  }

  suspend fun setDateRestOverride(programId: String, dateEpochDay: Long, notes: String = "") {
    db.withTransaction {
      db.programDao().deleteExceptionsForDate(programId, dateEpochDay)
      db.programDao().insertScheduleException(
        ScheduleExceptionEntity(
          id = "ex_${UUID.randomUUID().toString().take(8)}",
          programId = programId,
          dateEpochDay = dateEpochDay,
          exceptionType = ScheduleExceptionType.REST_OVERRIDE.name,
          workoutTemplateId = null,
          notes = notes
        )
      )
    }
  }

  suspend fun addOneTimeWorkoutException(
    programId: String,
    dateEpochDay: Long,
    workoutTemplateId: String,
    notes: String = ""
  ) {
    db.withTransaction {
      db.programDao().deleteExceptionsForDate(programId, dateEpochDay)
      db.programDao().insertScheduleException(
        ScheduleExceptionEntity(
          id = "ex_${UUID.randomUUID().toString().take(8)}",
          programId = programId,
          dateEpochDay = dateEpochDay,
          exceptionType = ScheduleExceptionType.EXTRA_WORKOUT.name,
          workoutTemplateId = workoutTemplateId,
          notes = notes
        )
      )
    }
  }

  suspend fun clearDateException(programId: String, dateEpochDay: Long) {
    db.programDao().deleteExceptionsForDate(programId, dateEpochDay)
  }

  private suspend fun recordProgramVersion(
    programId: String,
    changeSummary: String,
    incrementVersion: Boolean = true
  ) {
    val program = db.programDao().getProgramById(programId) ?: return
    val newVersionNum = if (incrementVersion) program.currentVersionNumber + 1 else program.currentVersionNumber
    val updatedProgram = program.copy(
      currentVersionNumber = newVersionNum,
      updatedAt = System.currentTimeMillis()
    )
    val workouts = db.programDao().getWorkoutsForProgramOnce(programId)
    val exercises = workouts.flatMap { db.programDao().getTemplateExercisesOnce(it.id) }
    val slots = db.programDao().getScheduleSlotsForProgramOnce(programId)
    val snapshotJson = snapshotAdapter.toJson(
      ProgramSnapshotPayload(updatedProgram, workouts, exercises, slots)
    )
    db.withTransaction {
      db.programDao().updateProgram(updatedProgram)
      db.programDao().insertProgramVersion(
        ProgramVersionEntity(
          id = "pv_${programId}_v${newVersionNum}_${System.currentTimeMillis()}",
          programId = programId,
          versionNumber = newVersionNum,
          snapshotJson = snapshotJson,
          changeSummary = changeSummary
        )
      )
    }
  }

  // --- Exercises & Equipment ---

  suspend fun toggleExerciseFavorite(exerciseId: String, favorite: Boolean) =
    db.exerciseDao().setFavorite(exerciseId, favorite)

  suspend fun toggleExerciseHidden(exerciseId: String, hidden: Boolean) =
    db.exerciseDao().setHidden(exerciseId, hidden)

  suspend fun updateExercisePersonalNotes(exerciseId: String, notes: String) =
    db.exerciseDao().updatePersonalNotes(exerciseId, notes)

  suspend fun saveCustomExercise(exercise: ExerciseEntity) =
    db.exerciseDao().insertExercise(exercise)

  suspend fun deleteExercise(exerciseId: String) {
    // Only removes from current exercise library; historical SessionExerciseRecordEntity rows preserve snapshots!
    db.exerciseDao().deleteVariationsByExerciseId(exerciseId)
    db.exerciseDao().deleteExerciseById(exerciseId)
  }

  suspend fun getExerciseDetail(exerciseId: String): ExerciseDetailFull? {
    val all = db.exerciseDao().getAllExercisesOnce()
    val map = all.associateBy { it.id }
    val ex = map[exerciseId] ?: return null
    val variations = db.exerciseDao().getAllVariationsOnce().filter { it.baseExerciseId == exerciseId }
    val alts = ex.alternativeIdsCsv.split(",").mapNotNull { map[it.trim()] }
    val easier = ex.easierIdsCsv.split(",").mapNotNull { map[it.trim()] }
    val harder = ex.harderIdsCsv.split(",").mapNotNull { map[it.trim()] }
    return ExerciseDetailFull(ex, variations, alts, easier, harder)
  }

  suspend fun toggleEquipmentAvailability(id: String, available: Boolean) =
    db.equipmentDao().setAvailability(id, available)

  suspend fun addCustomEquipment(nameEn: String, nameAr: String) {
    val key = "CUSTOM_${nameEn.uppercase().replace(Regex("[^A-Z0-9]+"), "_").take(16)}"
    db.equipmentDao().insertEquipment(
      CustomEquipmentEntity(
        id = "eq_${UUID.randomUUID().toString().take(8)}",
        key = key,
        nameEn = nameEn.trim(),
        nameAr = nameAr.trim().ifBlank { nameEn.trim() },
        isAvailable = true,
        isBuiltIn = false
      )
    )
  }

  suspend fun deleteCustomEquipment(id: String) =
    db.equipmentDao().deleteCustomEquipment(id)

  // --- Live Workout Session Engine ---

  suspend fun startWorkoutSessionFromTemplate(
    templateId: String,
    dateEpochDay: Long = DateUtil.todayEpochDay(),
    isUnscheduled: Boolean = false
  ): String {
    // If an active unfinished session already exists, return it instead of silently clobbering it
    val existingActive = db.sessionDao().getActiveSessionOnce()
    if (existingActive != null) {
      prefs.setActiveWorkoutSessionId(existingActive.id)
      return existingActive.id
    }

    val template = db.programDao().getWorkoutTemplateById(templateId)
      ?: throw IllegalArgumentException("Workout template not found")
    val program = db.programDao().getProgramById(template.programId)
    val templateExercises = db.programDao().getTemplateExercisesOnce(templateId).sortedBy { it.orderIndex }
    val exercisesMap = db.exerciseDao().getAllExercisesOnce().associateBy { it.id }

    val now = System.currentTimeMillis()
    val sessionId = "sess_${UUID.randomUUID().toString().take(10)}"
    val session = WorkoutSessionEntity(
      id = sessionId,
      programId = program?.id,
      programNameSnapshot = program?.name ?: "Freestyle",
      programVersionNumber = program?.currentVersionNumber ?: 1,
      workoutTemplateId = template.id,
      workoutName = template.name,
      dateEpochDay = dateEpochDay,
      startTimeMillis = now,
      status = SessionStatus.IN_PROGRESS.name,
      lastResumedAtMillis = now,
      isUnscheduled = isUnscheduled
    )

    val records = templateExercises.mapIndexed { idx, wte ->
      val ex = exercisesMap[wte.exerciseId]
      SessionExerciseRecordEntity(
        id = "ser_${UUID.randomUUID().toString().take(10)}",
        sessionId = sessionId,
        originalExerciseId = wte.exerciseId,
        exerciseNameSnapshot = ex?.nameEn ?: wte.exerciseNameSnapshot,
        exerciseNameArSnapshot = ex?.nameAr ?: wte.exerciseNameSnapshot,
        sectionType = wte.sectionType,
        orderIndex = idx,
        plannedSets = wte.targetSets,
        plannedRepsMin = wte.targetRepsMin,
        plannedRepsMax = wte.targetRepsMax,
        plannedDurationSec = wte.targetDurationSec,
        plannedRestSec = wte.restSeconds,
        status = SessionExerciseStatus.PENDING.name,
        isAssisted = wte.isAssisted,
        notes = wte.notes
      )
    }

    db.withTransaction {
      db.sessionDao().insertSession(session)
      db.sessionDao().insertSessionExerciseRecords(records)
    }
    prefs.setActiveWorkoutSessionId(sessionId)
    return sessionId
  }

  suspend fun startCustomFreestyleSession(
    workoutName: String,
    exercises: List<ExerciseEntity>,
    dateEpochDay: Long = DateUtil.todayEpochDay()
  ): String {
    val existingActive = db.sessionDao().getActiveSessionOnce()
    if (existingActive != null) {
      prefs.setActiveWorkoutSessionId(existingActive.id)
      return existingActive.id
    }
    val now = System.currentTimeMillis()
    val sessionId = "sess_${UUID.randomUUID().toString().take(10)}"
    val activeProgram = db.programDao().getActiveProgramOnce()
    val session = WorkoutSessionEntity(
      id = sessionId,
      programId = activeProgram?.id,
      programNameSnapshot = activeProgram?.name ?: "Manual Session",
      programVersionNumber = activeProgram?.currentVersionNumber ?: 1,
      workoutTemplateId = null,
      workoutName = workoutName.trim().ifBlank { "Freestyle Workout" },
      dateEpochDay = dateEpochDay,
      startTimeMillis = now,
      status = SessionStatus.IN_PROGRESS.name,
      lastResumedAtMillis = now,
      isUnscheduled = true
    )
    val defaultRest = prefs.getSettingsOnce().defaultRestSeconds
    val records = exercises.mapIndexed { idx, ex ->
      SessionExerciseRecordEntity(
        id = "ser_${UUID.randomUUID().toString().take(10)}",
        sessionId = sessionId,
        originalExerciseId = ex.id,
        exerciseNameSnapshot = ex.nameEn,
        exerciseNameArSnapshot = ex.nameAr,
        sectionType = WorkoutSectionType.MAIN.name,
        orderIndex = idx,
        plannedSets = 3,
        plannedRepsMin = 8,
        plannedRepsMax = 12,
        plannedDurationSec = if (ex.exerciseType == ExerciseType.DURATION.name) 30 else null,
        plannedRestSec = defaultRest,
        status = SessionExerciseStatus.PENDING.name,
        isAssisted = ex.exerciseType == ExerciseType.ASSISTED.name
      )
    }
    db.withTransaction {
      db.sessionDao().insertSession(session)
      db.sessionDao().insertSessionExerciseRecords(records)
    }
    prefs.setActiveWorkoutSessionId(sessionId)
    return sessionId
  }

  suspend fun getSessionFull(sessionId: String): WorkoutSessionFull? {
    val session = db.sessionDao().getSessionById(sessionId) ?: return null
    val records = db.sessionDao().getExercisesForSessionOnce(sessionId).sortedBy { it.orderIndex }
    val allCompletedSessions = db.sessionDao().getAllSessionsOnce()
      .filter { it.status == SessionStatus.COMPLETED.name && it.id != sessionId }
      .associateBy { it.id }
    val allOtherRecords = db.sessionDao().getAllSessionExercisesOnce()
    val allSets = db.sessionDao().getAllSetRecordsOnce().groupBy { it.sessionExerciseRecordId }

    val items = records.map { rec ->
      val sets = allSets[rec.id].orEmpty().sortedBy { it.setNumber }
      val prevRec = allOtherRecords
        .filter {
          it.sessionId in allCompletedSessions &&
            it.status != SessionExerciseStatus.SKIPPED.name &&
            ((rec.originalExerciseId != null && it.originalExerciseId == rec.originalExerciseId) ||
              it.exerciseNameSnapshot == rec.exerciseNameSnapshot)
        }
        .maxByOrNull { allCompletedSessions[it.sessionId]?.dateEpochDay ?: 0L }

      val prevSummary = prevRec?.let { pr ->
        val pSets = allSets[pr.id].orEmpty().filter { it.isCompleted }.sortedBy { it.setNumber }
        if (pSets.isEmpty()) null
        else pSets.joinToString(" • ") { s ->
          if ((s.actualDurationSec ?: 0) > 0) "${s.actualDurationSec}s" else "${s.actualReps}"
        }
      }
      SessionExerciseWithSets(rec, sets, prevSummary)
    }
    return WorkoutSessionFull(session, items)
  }

  suspend fun logSet(
    sessionExerciseRecordId: String,
    targetReps: Int,
    actualReps: Int,
    actualDurationSec: Int?,
    isAssisted: Boolean,
    assistanceNotes: String,
    restUsedSec: Int
  ) {
    val existingSets = db.sessionDao().getSetsForExerciseRecordOnce(sessionExerciseRecordId)
    val nextSetNum = (existingSets.maxOfOrNull { it.setNumber } ?: 0) + 1
    val setRecord = SetRecordEntity(
      id = "set_${UUID.randomUUID().toString().take(10)}",
      sessionExerciseRecordId = sessionExerciseRecordId,
      setNumber = nextSetNum,
      targetReps = targetReps,
      actualReps = actualReps.coerceAtLeast(0),
      actualDurationSec = actualDurationSec?.coerceAtLeast(0),
      isAssisted = isAssisted,
      assistanceNotes = assistanceNotes.trim(),
      restUsedSec = restUsedSec.coerceAtLeast(0),
      completedAtMillis = System.currentTimeMillis(),
      isCompleted = true
    )
    db.sessionDao().insertSetRecord(setRecord)
    val rec = db.sessionDao().getAllSessionExercisesOnce().firstOrNull { it.id == sessionExerciseRecordId }
    if (rec != null && rec.status == SessionExerciseStatus.PENDING.name) {
      db.sessionDao().updateSessionExerciseRecord(rec.copy(status = SessionExerciseStatus.COMPLETED.name))
    }
  }

  suspend fun updateSetRecord(updated: SetRecordEntity) =
    db.sessionDao().updateSetRecord(updated)

  suspend fun deleteSetRecord(setId: String) =
    db.sessionDao().deleteSetRecordById(setId)

  suspend fun updateSessionExerciseMeta(
    recordId: String,
    difficultyRating: Int?,
    notes: String,
    isAssisted: Boolean,
    plannedSets: Int? = null
  ) {
    val rec = db.sessionDao().getAllSessionExercisesOnce().firstOrNull { it.id == recordId } ?: return
    db.sessionDao().updateSessionExerciseRecord(
      rec.copy(
        difficultyRating = difficultyRating,
        notes = notes,
        isAssisted = isAssisted,
        plannedSets = plannedSets ?: rec.plannedSets
      )
    )
  }

  suspend fun skipSessionExercise(recordId: String) {
    val rec = db.sessionDao().getAllSessionExercisesOnce().firstOrNull { it.id == recordId } ?: return
    db.sessionDao().updateSessionExerciseRecord(rec.copy(status = SessionExerciseStatus.SKIPPED.name))
  }

  suspend fun unskipSessionExercise(recordId: String) {
    val rec = db.sessionDao().getAllSessionExercisesOnce().firstOrNull { it.id == recordId } ?: return
    val hasSets = db.sessionDao().getSetsForExerciseRecordOnce(recordId).isNotEmpty()
    val newStatus = if (hasSets) SessionExerciseStatus.COMPLETED.name else SessionExerciseStatus.PENDING.name
    db.sessionDao().updateSessionExerciseRecord(rec.copy(status = newStatus))
  }

  suspend fun replaceSessionExercise(recordId: String, newExercise: ExerciseEntity) {
    val rec = db.sessionDao().getAllSessionExercisesOnce().firstOrNull { it.id == recordId } ?: return
    db.sessionDao().updateSessionExerciseRecord(
      rec.copy(
        originalExerciseId = newExercise.id,
        exerciseNameSnapshot = newExercise.nameEn,
        exerciseNameArSnapshot = newExercise.nameAr,
        plannedDurationSec = if (newExercise.exerciseType == ExerciseType.DURATION.name) 30 else null,
        isAssisted = newExercise.exerciseType == ExerciseType.ASSISTED.name,
        replacedFromExerciseName = rec.replacedFromExerciseName ?: rec.exerciseNameSnapshot
      )
    )
  }

  suspend fun addExtraExerciseToSession(sessionId: String, exercise: ExerciseEntity) {
    val existing = db.sessionDao().getExercisesForSessionOnce(sessionId)
    val defaultRest = prefs.getSettingsOnce().defaultRestSeconds
    db.sessionDao().insertSessionExerciseRecord(
      SessionExerciseRecordEntity(
        id = "ser_${UUID.randomUUID().toString().take(10)}",
        sessionId = sessionId,
        originalExerciseId = exercise.id,
        exerciseNameSnapshot = exercise.nameEn,
        exerciseNameArSnapshot = exercise.nameAr,
        sectionType = WorkoutSectionType.MAIN.name,
        orderIndex = existing.size,
        plannedSets = 3,
        plannedRepsMin = 8,
        plannedRepsMax = 12,
        plannedDurationSec = if (exercise.exerciseType == ExerciseType.DURATION.name) 30 else null,
        plannedRestSec = defaultRest,
        status = SessionExerciseStatus.PENDING.name,
        isAssisted = exercise.exerciseType == ExerciseType.ASSISTED.name
      )
    )
  }

  suspend fun pauseSession(sessionId: String) {
    val session = db.sessionDao().getSessionById(sessionId) ?: return
    if (session.status != SessionStatus.IN_PROGRESS.name) return
    val now = System.currentTimeMillis()
    val extraActive = session.lastResumedAtMillis?.let { (now - it).coerceAtLeast(0L) } ?: 0L
    db.sessionDao().updateSession(
      session.copy(
        status = SessionStatus.PAUSED.name,
        elapsedPausedMillis = session.elapsedPausedMillis + extraActive,
        lastResumedAtMillis = null
      )
    )
    prefs.setActiveWorkoutSessionId(sessionId)
  }

  suspend fun resumeSession(sessionId: String) {
    val session = db.sessionDao().getSessionById(sessionId) ?: return
    if (session.status != SessionStatus.PAUSED.name) return
    val now = System.currentTimeMillis()
    db.sessionDao().updateSession(
      session.copy(
        status = SessionStatus.IN_PROGRESS.name,
        lastResumedAtMillis = now
      )
    )
    prefs.setActiveWorkoutSessionId(sessionId)
  }

  suspend fun finishSession(sessionId: String, sessionNotes: String) {
    val session = db.sessionDao().getSessionById(sessionId) ?: return
    val now = System.currentTimeMillis()
    val extraActive = if (session.status == SessionStatus.IN_PROGRESS.name) {
      session.lastResumedAtMillis?.let { (now - it).coerceAtLeast(0L) } ?: 0L
    } else 0L
    val totalActiveMillis = session.elapsedPausedMillis + extraActive
    val records = db.sessionDao().getExercisesForSessionOnce(sessionId)
    val allSets = db.sessionDao().getAllSetRecordsOnce().groupBy { it.sessionExerciseRecordId }

    db.withTransaction {
      for (rec in records) {
        val sets = allSets[rec.id].orEmpty()
        if (rec.status == SessionExerciseStatus.PENDING.name) {
          val finalStatus = if (sets.isNotEmpty()) SessionExerciseStatus.COMPLETED.name else SessionExerciseStatus.SKIPPED.name
          db.sessionDao().updateSessionExerciseRecord(rec.copy(status = finalStatus))
        }
      }
      db.sessionDao().updateSession(
        session.copy(
          status = SessionStatus.COMPLETED.name,
          finishTimeMillis = now,
          elapsedPausedMillis = totalActiveMillis,
          lastResumedAtMillis = null,
          notes = sessionNotes.trim()
        )
      )
    }
    prefs.setActiveWorkoutSessionId(null)
  }

  suspend fun cancelSession(sessionId: String) {
    db.withTransaction {
      val records = db.sessionDao().getExercisesForSessionOnce(sessionId)
      for (rec in records) {
        db.sessionDao().deleteSetsForExerciseRecord(rec.id)
      }
      db.sessionDao().deleteExerciseRecordsForSession(sessionId)
      db.sessionDao().deleteSessionById(sessionId)
    }
    prefs.setActiveWorkoutSessionId(null)
  }

  suspend fun correctHistoricalSession(
    sessionId: String,
    updatedSets: List<SetRecordEntity>,
    updatedSessionNotes: String,
    correctionReason: String
  ) {
    val session = db.sessionDao().getSessionById(sessionId) ?: return
    db.withTransaction {
      for (s in updatedSets) {
        db.sessionDao().updateSetRecord(s)
      }
      // Preserve original session.dateEpochDay and startTimeMillis! Record correction audit fields.
      db.sessionDao().updateSession(
        session.copy(
          notes = updatedSessionNotes,
          wasCorrected = true,
          correctionNotes = correctionReason.trim().ifBlank { "Manual log correction" },
          lastCorrectedAt = System.currentTimeMillis()
        )
      )
    }
  }

  suspend fun logManualHistoricalWorkout(
    workoutName: String,
    dateEpochDay: Long,
    exercisesWithReps: List<Pair<ExerciseEntity, List<Int>>>,
    notes: String
  ): String {
    val now = System.currentTimeMillis()
    val startMillis = DateUtil.epochDayToStartOfDayMillis(dateEpochDay) + 14 * 3600_000L
    val sessionId = "sess_${UUID.randomUUID().toString().take(10)}"
    val activeProg = db.programDao().getActiveProgramOnce()

    db.withTransaction {
      db.sessionDao().insertSession(
        WorkoutSessionEntity(
          id = sessionId,
          programId = activeProg?.id,
          programNameSnapshot = activeProg?.name ?: "Manual Log",
          programVersionNumber = activeProg?.currentVersionNumber ?: 1,
          workoutTemplateId = null,
          workoutName = workoutName.trim().ifBlank { "Logged Workout" },
          dateEpochDay = dateEpochDay,
          startTimeMillis = startMillis,
          finishTimeMillis = startMillis + 45 * 60_000L,
          status = SessionStatus.COMPLETED.name,
          elapsedPausedMillis = 45 * 60_000L,
          isUnscheduled = true,
          notes = notes.trim()
        )
      )
      exercisesWithReps.forEachIndexed { idx, (ex, repsList) ->
        val recId = "ser_${UUID.randomUUID().toString().take(10)}"
        db.sessionDao().insertSessionExerciseRecord(
          SessionExerciseRecordEntity(
            id = recId,
            sessionId = sessionId,
            originalExerciseId = ex.id,
            exerciseNameSnapshot = ex.nameEn,
            exerciseNameArSnapshot = ex.nameAr,
            sectionType = WorkoutSectionType.MAIN.name,
            orderIndex = idx,
            plannedSets = repsList.size.coerceAtLeast(1),
            plannedRepsMin = repsList.minOrNull() ?: 8,
            plannedRepsMax = repsList.maxOrNull() ?: 12,
            status = SessionExerciseStatus.COMPLETED.name
          )
        )
        val sets = repsList.mapIndexed { sIdx, reps ->
          SetRecordEntity(
            id = "set_${UUID.randomUUID().toString().take(10)}",
            sessionExerciseRecordId = recId,
            setNumber = sIdx + 1,
            targetReps = reps,
            actualReps = reps,
            actualDurationSec = if (ex.exerciseType == ExerciseType.DURATION.name) reps else null,
            completedAtMillis = now
          )
        }
        db.sessionDao().insertSetRecords(sets)
      }
    }
    return sessionId
  }

  // --- Skills ---

  suspend fun createSkill(
    nameEn: String,
    nameAr: String,
    personalGoal: String,
    completionCriteria: String,
    linkedExerciseId: String?,
    stageTitlesEn: List<String>
  ): String {
    val skillId = "skill_${UUID.randomUUID().toString().take(8)}"
    val skill = SkillProgressionEntity(
      id = skillId,
      nameEn = nameEn.trim(),
      nameAr = nameAr.trim().ifBlank { nameEn.trim() },
      linkedExerciseId = linkedExerciseId,
      currentStageIndex = 0,
      personalGoal = personalGoal.trim(),
      completionCriteria = completionCriteria.trim()
    )
    val stages = stageTitlesEn.filter { it.isNotBlank() }.mapIndexed { idx, title ->
      SkillStageEntity(
        id = "st_${UUID.randomUUID().toString().take(8)}",
        skillId = skillId,
        stageOrder = idx,
        titleEn = title.trim(),
        titleAr = title.trim(),
        isCustom = true
      )
    }
    db.withTransaction {
      db.skillDao().insertSkill(skill)
      if (stages.isNotEmpty()) db.skillDao().insertStages(stages)
    }
    return skillId
  }

  suspend fun addSkillStage(
    skillId: String,
    titleEn: String,
    titleAr: String,
    prereqNote: String
  ) {
    val current = db.skillDao().getStagesForSkillOnce(skillId)
    db.skillDao().insertStage(
      SkillStageEntity(
        id = "st_${UUID.randomUUID().toString().take(8)}",
        skillId = skillId,
        stageOrder = current.size,
        titleEn = titleEn.trim(),
        titleAr = titleAr.trim().ifBlank { titleEn.trim() },
        prerequisiteNoteEn = prereqNote.trim(),
        prerequisiteNoteAr = prereqNote.trim(),
        isCustom = true
      )
    )
  }

  suspend fun setSkillCurrentStage(skillId: String, stageIndex: Int) {
    val skill = db.skillDao().getAllSkillsOnce().firstOrNull { it.id == skillId } ?: return
    db.skillDao().updateSkill(
      skill.copy(currentStageIndex = stageIndex.coerceAtLeast(0), updatedAt = System.currentTimeMillis())
    )
  }

  suspend fun toggleSkillStageCompleted(stage: SkillStageEntity) {
    val completed = !stage.isCompleted
    db.skillDao().updateStage(
      stage.copy(
        isCompleted = completed,
        completedAtMillis = if (completed) System.currentTimeMillis() else null
      )
    )
  }

  suspend fun updateSkillGoalAndCriteria(
    skillId: String,
    personalGoal: String,
    completionCriteria: String,
    notes: String
  ) {
    val skill = db.skillDao().getAllSkillsOnce().firstOrNull { it.id == skillId } ?: return
    db.skillDao().updateSkill(
      skill.copy(
        personalGoal = personalGoal.trim(),
        completionCriteria = completionCriteria.trim(),
        notes = notes.trim(),
        updatedAt = System.currentTimeMillis()
      )
    )
  }

  suspend fun logSkillPractice(
    skillId: String,
    stageId: String?,
    durationSec: Int,
    qualityRating: Int,
    notes: String,
    dateEpochDay: Long = DateUtil.todayEpochDay()
  ) {
    db.skillDao().insertPracticeLog(
      SkillPracticeLogEntity(
        id = "spl_${UUID.randomUUID().toString().take(8)}",
        skillId = skillId,
        stageId = stageId,
        dateEpochDay = dateEpochDay,
        durationSec = durationSec.coerceAtLeast(0),
        qualityRating = qualityRating.coerceIn(1, 5),
        notes = notes.trim()
      )
    )
  }

  // --- Recovery Check-ins ---

  suspend fun saveRecoveryCheckIn(
    dateEpochDay: Long,
    sleepQuality: Int,
    energyLevel: Int,
    generalFatigue: Int,
    recoveryFeeling: Int,
    hasPainOrDiscomfort: Boolean,
    discomfortArea: String,
    notes: String
  ) {
    val existing = db.recoveryDao().getCheckInForDate(dateEpochDay)
    db.recoveryDao().insertCheckIn(
      RecoveryCheckInEntity(
        id = existing?.id ?: "rec_${UUID.randomUUID().toString().take(8)}",
        dateEpochDay = dateEpochDay,
        sleepQuality = sleepQuality.coerceIn(1, 5),
        energyLevel = energyLevel.coerceIn(1, 5),
        generalFatigue = generalFatigue.coerceIn(1, 5),
        recoveryFeeling = recoveryFeeling.coerceIn(1, 5),
        hasPainOrDiscomfort = hasPainOrDiscomfort,
        discomfortArea = if (hasPainOrDiscomfort) discomfortArea.trim() else "",
        notes = notes.trim()
      )
    )
  }

  // --- Backup, Restore & Reset ---

  suspend fun exportBackupJson(): String = backupManager.exportToJson()

  suspend fun restoreBackupJson(json: String): Result<BackupRestoreSummary> =
    backupManager.restoreFromJson(json)

  suspend fun resetUserData(preserveCustomExercises: Boolean = false) {
    val savedExercises = if (preserveCustomExercises) {
      db.exerciseDao().getAllExercisesOnce().filter { it.isCustom }
    } else emptyList()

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

      db.exerciseDao().insertExercises(DatabaseSeeder.defaultExercises() + savedExercises)
      db.exerciseDao().insertVariations(DatabaseSeeder.defaultVariations())
      db.equipmentDao().insertEquipmentList(DatabaseSeeder.defaultEquipment())
      val (skills, stages) = DatabaseSeeder.defaultSkills()
      db.skillDao().insertSkills(skills)
      db.skillDao().insertStages(stages)
      val seed = DatabaseSeeder.defaultProgramSeed()
      db.programDao().insertProgram(seed.program)
      db.programDao().insertWorkoutTemplates(seed.workouts)
      db.programDao().insertTemplateExercises(seed.workoutExercises)
      db.programDao().insertScheduleSlots(seed.scheduleSlots)
      db.programDao().insertProgramVersion(seed.initialVersion)
    }
    prefs.setActiveWorkoutSessionId(null)
  }
}
