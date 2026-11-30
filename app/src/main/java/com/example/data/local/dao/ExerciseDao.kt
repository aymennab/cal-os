package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.ExerciseVariationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
  @Query("SELECT * FROM exercises ORDER BY isFavorite DESC, nameEn ASC")
  fun observeAllExercises(): Flow<List<ExerciseEntity>>

  @Query("SELECT * FROM exercises ORDER BY nameEn ASC")
  suspend fun getAllExercisesOnce(): List<ExerciseEntity>

  @Query("SELECT * FROM exercises WHERE id = :id LIMIT 1")
  suspend fun getExerciseById(id: String): ExerciseEntity?

  @Query("SELECT * FROM exercise_variations")
  fun observeAllVariations(): Flow<List<ExerciseVariationEntity>>

  @Query("SELECT * FROM exercise_variations WHERE baseExerciseId = :exerciseId")
  fun observeVariationsForExercise(exerciseId: String): Flow<List<ExerciseVariationEntity>>

  @Query("SELECT * FROM exercise_variations")
  suspend fun getAllVariationsOnce(): List<ExerciseVariationEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExercises(items: List<ExerciseEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExercise(item: ExerciseEntity)

  @Update
  suspend fun updateExercise(item: ExerciseEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVariations(items: List<ExerciseVariationEntity>)

  @Query("UPDATE exercises SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
  suspend fun setFavorite(id: String, isFavorite: Boolean, updatedAt: Long = System.currentTimeMillis())

  @Query("UPDATE exercises SET isHidden = :isHidden, updatedAt = :updatedAt WHERE id = :id")
  suspend fun setHidden(id: String, isHidden: Boolean, updatedAt: Long = System.currentTimeMillis())

  @Query("UPDATE exercises SET personalNotes = :notes, updatedAt = :updatedAt WHERE id = :id")
  suspend fun updatePersonalNotes(id: String, notes: String, updatedAt: Long = System.currentTimeMillis())

  @Query("DELETE FROM exercises WHERE id = :id")
  suspend fun deleteExerciseById(id: String)

  @Query("DELETE FROM exercise_variations WHERE baseExerciseId = :exerciseId")
  suspend fun deleteVariationsByExerciseId(exerciseId: String)

  @Query("DELETE FROM exercises")
  suspend fun clearAllExercises()

  @Query("DELETE FROM exercise_variations")
  suspend fun clearAllVariations()
}
