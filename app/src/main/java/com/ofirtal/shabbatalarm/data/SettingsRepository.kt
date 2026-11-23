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
import com.ofirtal.shabbatalarm.location.WorldClockCities
import com.ofirtal.shabbatalarm.location.WorldClockCity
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
        // Saved as text with commas, e.g. "new_york,london", to keep the order.
        val WORLD_CLOCK_CITY_IDS = stringPreferencesKey("world_clock_city_ids")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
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

    /** The user's clock format: true = 24h, false = 12h, null = not chosen, so follow the phone. */
    val use24Hour: Flow<Boolean?> = preferences.map { preferences ->
        preferences[Keys.USE_24_HOUR]
    }

    suspend fun setUse24Hour(use24Hour: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.USE_24_HOUR] = use24Hour
        }
    }

    /** The World Clock cities, in the order the user added them. */
    val worldClockCities: Flow<List<WorldClockCity>> = preferences.map { preferences ->
        worldClockCityIds(preferences).mapNotNull { WorldClockCities.byId(it) }
    }

    /**
     * Adds a city to the World Clock (if it isn't there already).
     * @param position Where to put it. null = at the end. Used by "Undo" to put it back in place.
     */
    suspend fun addWorldClockCity(city: WorldClockCity, position: Int? = null) {
        dataStore.edit { preferences ->
            val ids = worldClockCityIds(preferences).toMutableList()
            if (city.id !in ids) {
                ids.add((position ?: ids.size).coerceIn(0, ids.size), city.id)
                preferences[Keys.WORLD_CLOCK_CITY_IDS] = ids.joinToString(",")
            }
        }
    }

    suspend fun removeWorldClockCity(city: WorldClockCity) {
        dataStore.edit { preferences ->
            val ids = worldClockCityIds(preferences) - city.id
            preferences[Keys.WORLD_CLOCK_CITY_IDS] = ids.joinToString(",")
        }
    }

    /**
     * The saved city ids.
     * Never saved before (null) = the default cities.
     * Saved as "" = the user removed them all, so the list is really empty.
     */
    private fun worldClockCityIds(preferences: Preferences): List<String> {
        val saved = preferences[Keys.WORLD_CLOCK_CITY_IDS] ?: return WorldClockCities.DEFAULT_IDS
        return if (saved.isEmpty()) emptyList() else saved.split(",")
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
