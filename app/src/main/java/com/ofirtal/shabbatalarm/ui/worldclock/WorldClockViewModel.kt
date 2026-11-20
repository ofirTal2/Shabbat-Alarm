package com.ofirtal.shabbatalarm.ui.worldclock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ofirtal.shabbatalarm.data.SettingsRepository
import com.ofirtal.shabbatalarm.data.settingsDataStore
import com.ofirtal.shabbatalarm.location.WorldClockCities
import com.ofirtal.shabbatalarm.location.WorldClockCity
import com.ofirtal.shabbatalarm.worldclock.CityTime
import com.ofirtal.shabbatalarm.worldclock.cityTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

/** Everything the World Clock screen needs to draw itself. */
data class WorldClockUiState(
    /** The phone's own time, shown big at the top. */
    val phoneTime: ZonedDateTime,
    /** The user's cities, in their order. */
    val cities: List<CityTime>,
    /** Cities the user can still add (not already in the list). */
    val citiesToAdd: List<WorldClockCity>,
)

/** Builds the screen state for one moment. A plain function, so it is easy to test. */
fun buildWorldClockUiState(
    now: Instant,
    phoneZone: ZoneId,
    chosenCities: List<WorldClockCity>,
) = WorldClockUiState(
    phoneTime = now.atZone(phoneZone),
    cities = chosenCities.map { cityTime(it, now, phoneZone) },
    citiesToAdd = WorldClockCities.ALL - chosenCities.toSet(),
)

/**
 * A Flow that gives the current time once now, and then again
 * exactly when each new minute starts (at :00 seconds). It never ends.
 */
fun minuteTicker(): Flow<Instant> = flow {
    while (true) {
        val now = Instant.now()
        emit(now)
        val nextMinute = now.truncatedTo(ChronoUnit.MINUTES).plus(1, ChronoUnit.MINUTES)
        // delay = wait without blocking the app (a coroutine pause, not Thread.sleep).
        delay(Duration.between(now, nextMinute).toMillis())
    }
}

class WorldClockViewModel(private val settings: SettingsRepository) : ViewModel() {

    /**
     * Updates every minute, and whenever the user adds or removes a city.
     * Starts as null while the saved list is being read.
     */
    val uiState: StateFlow<WorldClockUiState?> =
        combine(minuteTicker(), settings.worldClockCities) { now, cities ->
            // Read the phone's time zone each time, in case the user changed it (e.g. after a flight).
            buildWorldClockUiState(now, ZoneId.systemDefault(), cities)
        }.stateIn(
            scope = viewModelScope,
            // While no screen is watching (5 seconds after leaving the tab), the ticker stops.
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    fun addCity(city: WorldClockCity) {
        viewModelScope.launch { settings.addWorldClockCity(city) }
    }

    fun removeCity(city: WorldClockCity) {
        viewModelScope.launch { settings.removeWorldClockCity(city) }
    }

    /** "Undo" after a swipe: puts the city back where it was. */
    fun restoreCity(city: WorldClockCity, position: Int) {
        viewModelScope.launch { settings.addWorldClockCity(city, position) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                WorldClockViewModel(SettingsRepository(application.settingsDataStore))
            }
        }
    }
}
