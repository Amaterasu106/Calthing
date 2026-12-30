package com.calthing.app

import android.app.Application
import com.calthing.app.data.local.CalthingDatabase
import com.calthing.app.data.preferences.ThemePreferencesRepository
import com.calthing.app.data.repository.CalculatorRepository

class CalthingApplication : Application() {
    val database: CalthingDatabase by lazy {
        CalthingDatabase.getInstance(this)
    }

    val themePreferences: ThemePreferencesRepository by lazy {
        ThemePreferencesRepository(this)
    }

    val calculatorRepository: CalculatorRepository by lazy {
        CalculatorRepository(
            calculationDao = database.calculationDao(),
            themePreferences = themePreferences
        )
    }
}
