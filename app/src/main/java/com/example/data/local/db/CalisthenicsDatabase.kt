package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.EquipmentDao
import com.example.data.local.dao.ExerciseDao
import com.example.data.local.dao.ProgramDao
import com.example.data.local.dao.RecoveryDao
import com.example.data.local.dao.SessionDao
import com.example.data.local.dao.SkillDao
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

@Database(
  entities = [
    ExerciseEntity::class,
    ExerciseVariationEntity::class,
    TrainingProgramEntity::class,
    ProgramVersionEntity::class,
    WorkoutTemplateEntity::class,
    WorkoutTemplateExerciseEntity::class,
    WeeklyScheduleSlotEntity::class,
    ScheduleExceptionEntity::class,
    WorkoutSessionEntity::class,
    SessionExerciseRecordEntity::class,
    SetRecordEntity::class,
    SkillProgressionEntity::class,
    SkillStageEntity::class,
    SkillPracticeLogEntity::class,
    RecoveryCheckInEntity::class,
    CustomEquipmentEntity::class
  ],
  version = 2,
  exportSchema = false
)
abstract class CalisthenicsDatabase : RoomDatabase() {
  abstract fun exerciseDao(): ExerciseDao
  abstract fun programDao(): ProgramDao
  abstract fun sessionDao(): SessionDao
  abstract fun skillDao(): SkillDao
  abstract fun recoveryDao(): RecoveryDao
  abstract fun equipmentDao(): EquipmentDao

  companion object {
    const val DATABASE_NAME = "calisthenics_os.db"

    val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          "ALTER TABLE training_programs ADD COLUMN trainingFocus TEXT NOT NULL DEFAULT 'Balanced Calisthenics'"
        )
      }
    }

    fun build(context: Context): CalisthenicsDatabase {
      return Room.databaseBuilder(
        context.applicationContext,
        CalisthenicsDatabase::class.java,
        DATABASE_NAME
      )
        .addMigrations(MIGRATION_1_2)
        .build()
    }
  }
}
