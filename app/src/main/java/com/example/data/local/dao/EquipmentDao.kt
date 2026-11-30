package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.CustomEquipmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentDao {
  @Query("SELECT * FROM equipment_items ORDER BY isBuiltIn DESC, nameEn ASC")
  fun observeAllEquipment(): Flow<List<CustomEquipmentEntity>>

  @Query("SELECT * FROM equipment_items")
  suspend fun getAllEquipmentOnce(): List<CustomEquipmentEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEquipment(item: CustomEquipmentEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEquipmentList(items: List<CustomEquipmentEntity>)

  @Query("UPDATE equipment_items SET isAvailable = :isAvailable WHERE id = :id")
  suspend fun setAvailability(id: String, isAvailable: Boolean)

  @Query("DELETE FROM equipment_items WHERE id = :id AND isBuiltIn = 0")
  suspend fun deleteCustomEquipment(id: String)

  @Query("DELETE FROM equipment_items")
  suspend fun clearAllEquipment()
}
