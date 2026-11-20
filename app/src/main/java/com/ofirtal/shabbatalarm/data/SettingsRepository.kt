package com.ofirtal.shabbatalarm.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ofirtal.shabbatalarm.location.Cities
import com.ofirtal.shabbatalarm.location.City
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * The app's settings file on the phone ("settings.preferences_pb").
 * `by preferencesDataStore` makes sure the whole app shares one instance.
 */
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Saves and reads the user's settings.
 *
 * The rest of the app talks to this class, not to DataStore directly,
 * so the way settings are stored can change without touching the screens.
 */
class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    /** The names ("keys") of the saved values. */
    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val SHOW_ALL_ZMANIM = booleanPreferencesKey("show_all_zmanim")
    }

    /** All saved settings. If the file can't be read, use empty settings instead of crashing. */
    private val preferences: Flow<Preferences> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }

    /**
     * The chosen city. A Flow gives the current value and then a new value
     * every time it changes, so the screen updates by itself.
     * If nothing was saved yet, or the saved id is unknown, gives the default city.
     */
    val city: Flow<City> = preferences.map { preferences ->
        preferences[Keys.CITY_ID]?.let { Cities.byId(it) } ?: Cities.DEFAULT
    }

    /** Whether the Zmanim screen shows all zmanim or only the main ones. Default: main only. */
    val showAllZmanim: Flow<Boolean> = preferences.map { preferences ->
        preferences[Keys.SHOW_ALL_ZMANIM] ?: false
    }

    suspend fun setShowAllZmanim(showAll: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.SHOW_ALL_ZMANIM] = showAll
        }
    }

    /** Saves the chosen city. `suspend` = it waits for the file write without freezing the screen. */
    suspend fun setCity(city: City) {
        dataStore.edit { preferences ->
            preferences[Keys.CITY_ID] = city.id
        }
    }
}
