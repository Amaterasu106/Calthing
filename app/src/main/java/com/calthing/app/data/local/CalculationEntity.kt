package com.calthing.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "expression")
    val expression: String,
    @ColumnInfo(name = "result")
    val result: String,
    @ColumnInfo(name = "timestamp_millis")
    val timestampMillis: Long
)
