package com.ofirtal.shabbatalarm.ui.zmanim

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ofirtal.shabbatalarm.data.SettingsRepository
import com.ofirtal.shabbatalarm.data.settingsDataStore
import com.ofirtal.shabbatalarm.location.City
import com.ofirtal.shabbatalarm.zmanim.Zman
import com.ofirtal.shabbatalarm.zmanim.ZmanType
import com.ofirtal.shabbatalarm.zmanim.ZmanimCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Everything the Zmanim screen needs to draw itself.
 *
 * @property zmanim Only the zmanim to show (all, or just the main ones), in time order.
 */
data class ZmanimUiState(
    val city: City,
    val date: LocalDate,
    val zmanim: List<Zman>,
    val showAllZmanim: Boolean,
)

/** The zmanim shown when "Show all" is off. Shabbat/holiday begins and ends are always here. */
val MAIN_ZMANIM = setOf(
    ZmanType.ALOS_HASHACHAR,
    ZmanType.SUNRISE,
    ZmanType.SOF_ZMAN_SHMA,
    ZmanType.CHATZOS,
    ZmanType.CANDLE_LIGHTING,
    ZmanType.SUNSET,
    ZmanType.HAVDALAH,
)

/**
 * Picks which zmanim to show. Keeps them in time order.
 * Nightfall is also shown on days without "Shabbat/Holiday ends",
 * so the day doesn't end at sunset. (On those days they'd be the same time.)
 */
fun visibleZmanim(all: List<Zman>, showAll: Boolean): List<Zman> {
    if (showAll) return all
    val hasShabbatOrHolidayEnd = all.any { it.type == ZmanType.HAVDALAH }
    return all.filter { zman ->
        zman.type in MAIN_ZMANIM || (zman.type == ZmanType.TZAIS && !hasShabbatOrHolidayEnd)
    }
}

/**
 * Builds the screen state for one city and one day.
 * A plain function (no Android, no coroutines), so it is easy to test.
 */
fun buildZmanimUiState(city: City, date: LocalDate, showAllZmanim: Boolean = false) = ZmanimUiState(
    city = city,
    date = date,
    zmanim = visibleZmanim(ZmanimCalculator(city).zmanimFor(date), showAllZmanim),
    showAllZmanim = showAllZmanim,
)

/**
 * Prepares the data for the Zmanim screen.
 * The screen only draws; this class reads the saved city and runs the calculator.
 * It survives screen rotation, so the work is not redone.
 */
class ZmanimViewModel(private val settings: SettingsRepository) : ViewModel() {

    /**
     * The current screen state. Updates by itself when the user picks another city
     * or taps "Show all".
     * Starts as null while the settings are being read (takes a few milliseconds).
     */
    val uiState: StateFlow<ZmanimUiState?> =
        // combine = whenever either setting changes, build a new state from both.
        combine(settings.city, settings.showAllZmanim) { city, showAll ->
            // "Today" in the city's time zone: when it's already Friday in Jerusalem,
            // it may still be Thursday in Los Angeles.
            buildZmanimUiState(city, LocalDate.now(city.zoneId), showAll)
        }
        .stateIn(
            scope = viewModelScope,
            // Stop listening 5 seconds after the screen goes away (not instantly,
            // so a quick rotation doesn't restart everything).
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    /** Called when the user picks a city. Saves it; uiState then updates by itself. */
    fun selectCity(city: City) {
        viewModelScope.launch {
            settings.setCity(city)
        }
    }

    /** Called when the user taps "Show all" / "Show fewer". The choice is saved. */
    fun setShowAllZmanim(showAll: Boolean) {
        viewModelScope.launch {
            settings.setShowAllZmanim(showAll)
        }
    }

    companion object {
        /** Tells Android how to create this ViewModel, since it needs a SettingsRepository. */
        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                ZmanimViewModel(SettingsRepository(application.settingsDataStore))
            }
        }
    }
}
