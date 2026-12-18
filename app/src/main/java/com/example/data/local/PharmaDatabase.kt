package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SyllabusTopicEntity::class,
        LocalNodeProgressEntity::class,
        LocalRewardProfileEntity::class,
        LocalStudyLogEntity::class,
        LocalStudyNoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PharmaDatabase : RoomDatabase() {
    abstract fun pharmaDao(): PharmaDao

    companion object {
        const val DATABASE_NAME = "pharmaquest_local.db"

        @Volatile
        private var INSTANCE: PharmaDatabase? = null

        fun getInstance(context: Context): PharmaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PharmaDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
