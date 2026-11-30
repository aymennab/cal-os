package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.RecoveryCheckInEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecoveryDao {
  @Query("SELECT * FROM recovery_check_ins ORDER BY dateEpochDay DESC, createdAt DESC")
  fun observeAllCheckIns(): Flow<List<RecoveryCheckInEntity>>

  @Query("SELECT * FROM recovery_check_ins")
  suspend fun getAllCheckInsOnce(): List<RecoveryCheckInEntity>

  @Query("SELECT * FROM recovery_check_ins WHERE dateEpochDay = :dateEpochDay ORDER BY createdAt DESC LIMIT 1")
  suspend fun getCheckInForDate(dateEpochDay: Long): RecoveryCheckInEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCheckIn(checkIn: RecoveryCheckInEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCheckIns(checkIns: List<RecoveryCheckInEntity>)

  @Query("DELETE FROM recovery_check_ins WHERE id = :id")
  suspend fun deleteCheckInById(id: String)

  @Query("DELETE FROM recovery_check_ins")
  suspend fun clearAllCheckIns()
}
