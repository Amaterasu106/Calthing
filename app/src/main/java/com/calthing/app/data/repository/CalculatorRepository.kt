package com.calthing.app.data.repository

import com.calthing.app.data.local.CalculationDao
import com.calthing.app.data.local.CalculationEntity
import com.calthing.app.data.preferences.ThemePreferencesRepository
import com.calthing.app.domain.CompletedCalculation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class HistoryRecord(
    val id: Long,
    val expression: String,
    val result: String,
    val timestampMillis: Long
)

class CalculatorRepository(
    private val calculationDao: CalculationDao,
    private val themePreferences: ThemePreferencesRepository
) {
    val historyRecords: Flow<List<HistoryRecord>> = calculationDao.observeLatest().map { entities ->
        entities.map { entity ->
            HistoryRecord(
                id = entity.id,
                expression = entity.expression,
                result = entity.result,
                timestampMillis = entity.timestampMillis
            )
        }
    }

    val isDarkMode: Flow<Boolean> = themePreferences.isDarkMode

    suspend fun saveCalculation(calculation: CompletedCalculation) {
        calculationDao.insertAndTrim(
            CalculationEntity(
                expression = calculation.expression,
                result = calculation.result,
                timestampMillis = calculation.timestampMillis
            )
        )
    }

    suspend fun clearHistoryWithSnapshot(): List<HistoryRecord> {
        val snapshot = calculationDao.getSnapshot().map {
            HistoryRecord(
                id = it.id,
                expression = it.expression,
                result = it.result,
                timestampMillis = it.timestampMillis
            )
        }
        calculationDao.clearAll()
        return snapshot
    }

    suspend fun restoreHistory(records: List<HistoryRecord>) {
        if (records.isEmpty()) return
        calculationDao.insertAll(
            records.map {
                CalculationEntity(
                    id = it.id,
                    expression = it.expression,
                    result = it.result,
                    timestampMillis = it.timestampMillis
                )
            }
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        themePreferences.setDarkMode(enabled)
    }

    suspend fun toggleDarkMode() {
        themePreferences.toggleDarkMode()
    }
}
