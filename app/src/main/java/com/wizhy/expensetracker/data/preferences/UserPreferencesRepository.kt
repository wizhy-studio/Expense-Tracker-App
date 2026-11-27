package com.wizhy.expensetracker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.wizhy.expensetracker.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_prefs",
)

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val defaultCurrencyCode: String = "INR",
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_CURRENCY = stringPreferencesKey("default_currency")
    }

    val preferences: Flow<UserPreferences> = context.userPrefsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                themeMode = ThemeMode.fromStored(prefs[Keys.THEME_MODE]),
                defaultCurrencyCode = prefs[Keys.DEFAULT_CURRENCY] ?: "INR",
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setDefaultCurrency(currencyCode: String) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_CURRENCY] = currencyCode.uppercase()
        }
    }
}
