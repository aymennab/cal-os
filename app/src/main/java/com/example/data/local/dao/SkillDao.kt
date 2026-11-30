package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.SkillPracticeLogEntity
import com.example.data.local.entity.SkillProgressionEntity
import com.example.data.local.entity.SkillStageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SkillDao {
  @Query("SELECT * FROM skill_progressions ORDER BY createdAt ASC")
  fun observeAllSkills(): Flow<List<SkillProgressionEntity>>

  @Query("SELECT * FROM skill_progressions")
  suspend fun getAllSkillsOnce(): List<SkillProgressionEntity>

  @Query("SELECT * FROM skill_stages ORDER BY stageOrder ASC")
  fun observeAllStages(): Flow<List<SkillStageEntity>>

  @Query("SELECT * FROM skill_stages WHERE skillId = :skillId ORDER BY stageOrder ASC")
  suspend fun getStagesForSkillOnce(skillId: String): List<SkillStageEntity>

  @Query("SELECT * FROM skill_stages")
  suspend fun getAllStagesOnce(): List<SkillStageEntity>

  @Query("SELECT * FROM skill_practice_logs ORDER BY dateEpochDay DESC, createdAt DESC")
  fun observeAllPracticeLogs(): Flow<List<SkillPracticeLogEntity>>

  @Query("SELECT * FROM skill_practice_logs")
  suspend fun getAllPracticeLogsOnce(): List<SkillPracticeLogEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSkill(skill: SkillProgressionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSkills(skills: List<SkillProgressionEntity>)

  @Update
  suspend fun updateSkill(skill: SkillProgressionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStage(stage: SkillStageEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStages(stages: List<SkillStageEntity>)

  @Update
  suspend fun updateStage(stage: SkillStageEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPracticeLog(log: SkillPracticeLogEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPracticeLogs(logs: List<SkillPracticeLogEntity>)

  @Query("DELETE FROM skill_practice_logs WHERE skillId = :skillId")
  suspend fun deletePracticeLogsBySkillId(skillId: String)

  @Query("DELETE FROM skill_stages WHERE skillId = :skillId")
  suspend fun deleteStagesBySkillId(skillId: String)

  @Query("DELETE FROM skill_progressions WHERE id = :skillId")
  suspend fun deleteSkillById(skillId: String)

  @Query("DELETE FROM skill_practice_logs")
  suspend fun clearAllPracticeLogs()

  @Query("DELETE FROM skill_stages")
  suspend fun clearAllStages()

  @Query("DELETE FROM skill_progressions")
  suspend fun clearAllSkills()
}
