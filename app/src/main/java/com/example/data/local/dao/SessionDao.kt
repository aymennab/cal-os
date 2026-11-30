package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.SessionExerciseRecordEntity
import com.example.data.local.entity.SetRecordEntity
import com.example.data.local.entity.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
  @Query("SELECT * FROM workout_sessions ORDER BY dateEpochDay DESC, startTimeMillis DESC")
  fun observeAllSessions(): Flow<List<WorkoutSessionEntity>>

  @Query("SELECT * FROM workout_sessions WHERE status IN ('IN_PROGRESS', 'PAUSED') ORDER BY startTimeMillis DESC LIMIT 1")
  fun observeActiveSession(): Flow<WorkoutSessionEntity?>

  @Query("SELECT * FROM workout_sessions WHERE status IN ('IN_PROGRESS', 'PAUSED') ORDER BY startTimeMillis DESC LIMIT 1")
  suspend fun getActiveSessionOnce(): WorkoutSessionEntity?

  @Query("SELECT * FROM workout_sessions WHERE id = :id LIMIT 1")
  suspend fun getSessionById(id: String): WorkoutSessionEntity?

  @Query("SELECT * FROM workout_sessions WHERE id = :id LIMIT 1")
  fun observeSessionById(id: String): Flow<WorkoutSessionEntity?>

  @Query("SELECT * FROM workout_sessions")
  suspend fun getAllSessionsOnce(): List<WorkoutSessionEntity>

  @Query("SELECT * FROM session_exercise_records WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
  fun observeExercisesForSession(sessionId: String): Flow<List<SessionExerciseRecordEntity>>

  @Query("SELECT * FROM session_exercise_records WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
  suspend fun getExercisesForSessionOnce(sessionId: String): List<SessionExerciseRecordEntity>

  @Query("SELECT * FROM session_exercise_records")
  fun observeAllSessionExercises(): Flow<List<SessionExerciseRecordEntity>>

  @Query("SELECT * FROM session_exercise_records")
  suspend fun getAllSessionExercisesOnce(): List<SessionExerciseRecordEntity>

  @Query("SELECT * FROM set_records ORDER BY setNumber ASC")
  fun observeAllSetRecords(): Flow<List<SetRecordEntity>>

  @Query("SELECT * FROM set_records WHERE sessionExerciseRecordId = :recordId ORDER BY setNumber ASC")
  suspend fun getSetsForExerciseRecordOnce(recordId: String): List<SetRecordEntity>

  @Query("SELECT * FROM set_records")
  suspend fun getAllSetRecordsOnce(): List<SetRecordEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSession(session: WorkoutSessionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSessions(sessions: List<WorkoutSessionEntity>)

  @Update
  suspend fun updateSession(session: WorkoutSessionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSessionExerciseRecord(record: SessionExerciseRecordEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSessionExerciseRecords(records: List<SessionExerciseRecordEntity>)

  @Update
  suspend fun updateSessionExerciseRecord(record: SessionExerciseRecordEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSetRecord(setRecord: SetRecordEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSetRecords(setRecords: List<SetRecordEntity>)

  @Update
  suspend fun updateSetRecord(setRecord: SetRecordEntity)

  @Query("DELETE FROM set_records WHERE id = :setId")
  suspend fun deleteSetRecordById(setId: String)

  @Query("DELETE FROM set_records WHERE sessionExerciseRecordId = :recordId")
  suspend fun deleteSetsForExerciseRecord(recordId: String)

  @Query("DELETE FROM session_exercise_records WHERE sessionId = :sessionId")
  suspend fun deleteExerciseRecordsForSession(sessionId: String)

  @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
  suspend fun deleteSessionById(sessionId: String)

  @Query("DELETE FROM set_records")
  suspend fun clearAllSetRecords()

  @Query("DELETE FROM session_exercise_records")
  suspend fun clearAllSessionExerciseRecords()

  @Query("DELETE FROM workout_sessions")
  suspend fun clearAllSessions()
}
