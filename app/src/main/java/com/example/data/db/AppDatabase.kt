package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.GameRecord
import com.example.data.model.GameStat
import com.example.data.model.GeneratedArt
import com.example.data.model.UserProfile

@Database(
  entities = [UserProfile::class, GameRecord::class, GameStat::class, GeneratedArt::class],
  version = 3,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun userDao(): UserDao
  abstract fun gameRecordDao(): GameRecordDao
  abstract fun gameStatDao(): GameStatDao
  abstract fun generatedArtDao(): GeneratedArtDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "tp_world_database"
        )
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
