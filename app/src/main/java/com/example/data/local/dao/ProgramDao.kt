package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.ProgramVersionEntity
import com.example.data.local.entity.ScheduleExceptionEntity
import com.example.data.local.entity.TrainingProgramEntity
import com.example.data.local.entity.WeeklyScheduleSlotEntity
import com.example.data.local.entity.WorkoutTemplateEntity
import com.example.data.local.entity.WorkoutTemplateExerciseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgramDao {
  @Query("SELECT * FROM training_programs ORDER BY isActive DESC, updatedAt DESC")
  fun observeAllPrograms(): Flow<List<TrainingProgramEntity>>

  @Query("SELECT * FROM training_programs WHERE isActive = 1 LIMIT 1")
  fun observeActiveProgram(): Flow<TrainingProgramEntity?>

  @Query("SELECT * FROM training_programs WHERE isActive = 1 LIMIT 1")
  suspend fun getActiveProgramOnce(): TrainingProgramEntity?

  @Query("SELECT * FROM training_programs WHERE id = :id LIMIT 1")
  suspend fun getProgramById(id: String): TrainingProgramEntity?

  @Query("SELECT * FROM training_programs")
  suspend fun getAllProgramsOnce(): List<TrainingProgramEntity>

  @Query("SELECT * FROM program_versions WHERE programId = :programId ORDER BY versionNumber DESC")
  fun observeVersionsForProgram(programId: String): Flow<List<ProgramVersionEntity>>

  @Query("SELECT * FROM program_versions")
  suspend fun getAllVersionsOnce(): List<ProgramVersionEntity>

  @Query("SELECT * FROM workout_templates WHERE programId = :programId ORDER BY orderIndex ASC")
  fun observeWorkoutsForProgram(programId: String): Flow<List<WorkoutTemplateEntity>>

  @Query("SELECT * FROM workout_templates WHERE programId = :programId ORDER BY orderIndex ASC")
  suspend fun getWorkoutsForProgramOnce(programId: String): List<WorkoutTemplateEntity>

  @Query("SELECT * FROM workout_templates WHERE id = :id LIMIT 1")
  suspend fun getWorkoutTemplateById(id: String): WorkoutTemplateEntity?

  @Query("SELECT * FROM workout_templates")
  suspend fun getAllWorkoutTemplatesOnce(): List<WorkoutTemplateEntity>

  @Query("SELECT * FROM workout_template_exercises ORDER BY orderIndex ASC")
  fun observeAllTemplateExercises(): Flow<List<WorkoutTemplateExerciseEntity>>

  @Query("SELECT * FROM workout_template_exercises WHERE workoutTemplateId = :templateId ORDER BY orderIndex ASC")
  suspend fun getTemplateExercisesOnce(templateId: String): List<WorkoutTemplateExerciseEntity>

  @Query("SELECT * FROM workout_template_exercises")
  suspend fun getAllTemplateExercisesOnce(): List<WorkoutTemplateExerciseEntity>

  @Query("SELECT * FROM weekly_schedule_slots WHERE programId = :programId ORDER BY dayOfWeekIso ASC")
  fun observeScheduleSlotsForProgram(programId: String): Flow<List<WeeklyScheduleSlotEntity>>

  @Query("SELECT * FROM weekly_schedule_slots WHERE programId = :programId ORDER BY dayOfWeekIso ASC")
  suspend fun getScheduleSlotsForProgramOnce(programId: String): List<WeeklyScheduleSlotEntity>

  @Query("SELECT * FROM weekly_schedule_slots")
  suspend fun getAllScheduleSlotsOnce(): List<WeeklyScheduleSlotEntity>

  @Query("SELECT * FROM schedule_exceptions WHERE programId = :programId ORDER BY dateEpochDay ASC")
  fun observeScheduleExceptionsForProgram(programId: String): Flow<List<ScheduleExceptionEntity>>

  @Query("SELECT * FROM schedule_exceptions WHERE programId = :programId")
  suspend fun getScheduleExceptionsForProgramOnce(programId: String): List<ScheduleExceptionEntity>

  @Query("SELECT * FROM schedule_exceptions")
  suspend fun getAllScheduleExceptionsOnce(): List<ScheduleExceptionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProgram(program: TrainingProgramEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPrograms(programs: List<TrainingProgramEntity>)

  @Update
  suspend fun updateProgram(program: TrainingProgramEntity)

  @Query("UPDATE training_programs SET isActive = CASE WHEN id = :activeProgramId THEN 1 ELSE 0 END")
  suspend fun setActiveProgram(activeProgramId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProgramVersion(version: ProgramVersionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProgramVersions(versions: List<ProgramVersionEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertWorkoutTemplate(template: WorkoutTemplateEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertWorkoutTemplates(templates: List<WorkoutTemplateEntity>)

  @Update
  suspend fun updateWorkoutTemplate(template: WorkoutTemplateEntity)

  @Query("DELETE FROM workout_templates WHERE id = :templateId")
  suspend fun deleteWorkoutTemplateById(templateId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTemplateExercise(item: WorkoutTemplateExerciseEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTemplateExercises(items: List<WorkoutTemplateExerciseEntity>)

  @Update
  suspend fun updateTemplateExercise(item: WorkoutTemplateExerciseEntity)

  @Query("DELETE FROM workout_template_exercises WHERE id = :id")
  suspend fun deleteTemplateExerciseById(id: String)

  @Query("DELETE FROM workout_template_exercises WHERE workoutTemplateId = :templateId")
  suspend fun deleteTemplateExercisesByTemplateId(templateId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertScheduleSlots(slots: List<WeeklyScheduleSlotEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertScheduleSlot(slot: WeeklyScheduleSlotEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertScheduleException(exception: ScheduleExceptionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertScheduleExceptions(exceptions: List<ScheduleExceptionEntity>)

  @Query("DELETE FROM schedule_exceptions WHERE programId = :programId AND dateEpochDay = :dateEpochDay")
  suspend fun deleteExceptionsForDate(programId: String, dateEpochDay: Long)

  @Query("DELETE FROM schedule_exceptions WHERE id = :id")
  suspend fun deleteExceptionById(id: String)

  @Query("DELETE FROM training_programs WHERE id = :programId")
  suspend fun deleteProgramById(programId: String)

  @Query("DELETE FROM weekly_schedule_slots WHERE programId = :programId")
  suspend fun deleteScheduleSlotsByProgramId(programId: String)

  @Query("DELETE FROM program_versions WHERE programId = :programId")
  suspend fun deleteVersionsByProgramId(programId: String)

  @Query("DELETE FROM schedule_exceptions WHERE programId = :programId")
  suspend fun deleteExceptionsByProgramId(programId: String)

  @Query("DELETE FROM training_programs")
  suspend fun clearAllPrograms()

  @Query("DELETE FROM program_versions")
  suspend fun clearAllVersions()

  @Query("DELETE FROM workout_templates")
  suspend fun clearAllWorkoutTemplates()

  @Query("DELETE FROM workout_template_exercises")
  suspend fun clearAllTemplateExercises()

  @Query("DELETE FROM weekly_schedule_slots")
  suspend fun clearAllScheduleSlots()

  @Query("DELETE FROM schedule_exceptions")
  suspend fun clearAllScheduleExceptions()
}
