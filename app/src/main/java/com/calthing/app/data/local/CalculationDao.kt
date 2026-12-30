package com.calthing.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationDao {
    @Query("SELECT * FROM calculation_history ORDER BY timestamp_millis DESC, id DESC LIMIT 100")
    fun observeLatest(): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculation_history ORDER BY timestamp_millis DESC, id DESC LIMIT 100")
    suspend fun getSnapshot(): List<CalculationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CalculationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CalculationEntity>)

    @Query(
        "DELETE FROM calculation_history WHERE id NOT IN " +
            "(SELECT id FROM calculation_history ORDER BY timestamp_millis DESC, id DESC LIMIT 100)"
    )
    suspend fun trimToLatest100()

    @Query("DELETE FROM calculation_history")
    suspend fun clearAll()

    @Transaction
    suspend fun insertAndTrim(entity: CalculationEntity) {
        insert(entity)
        trimToLatest100()
    }
}
