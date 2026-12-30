package com.calthing.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CalculationEntity::class],
    version = 1,
    exportSchema = true
)
abstract class CalthingDatabase : RoomDatabase() {
    abstract fun calculationDao(): CalculationDao

    companion object {
        @Volatile
        private var instance: CalthingDatabase? = null

        fun getInstance(context: Context): CalthingDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CalthingDatabase::class.java,
                    "calthing.db"
                ).build().also { instance = it }
            }
        }
    }
}
