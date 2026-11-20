package com.ofirtal.shabbatalarm.ui.zmanim

import com.ofirtal.shabbatalarm.location.Cities
import com.ofirtal.shabbatalarm.zmanim.ZmanType
import com.ofirtal.shabbatalarm.zmanim.ZmanimCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ZmanimUiStateTest {

    private val date = LocalDate.of(2026, 11, 20) // Friday
    private val shabbat = LocalDate.of(2026, 11, 21)
    private val wednesday = LocalDate.of(2026, 11, 18)

    @Test
    fun stateHasTheGivenCityAndDate() {
        val state = buildZmanimUiState(Cities.PARIS, date)
        assertEquals(Cities.PARIS, state.city)
        assertEquals(date, state.date)
    }

    @Test
    fun fridayMainListHasCandleLightingAndNightfall() {
        val types = buildZmanimUiState(Cities.JERUSALEM, date).zmanim.map { it.type }
        assertEquals(
            listOf(
                ZmanType.ALOS_HASHACHAR, ZmanType.SUNRISE, ZmanType.SOF_ZMAN_SHMA, ZmanType.CHATZOS,
                ZmanType.CANDLE_LIGHTING, ZmanType.SUNSET, ZmanType.TZAIS,
            ),
            types,
        )
    }

    @Test
    fun shabbatMainListShowsShabbatEndsInsteadOfNightfall() {
        val types = buildZmanimUiState(Cities.JERUSALEM, shabbat).zmanim.map { it.type }
        assertTrue(ZmanType.HAVDALAH in types)
        assertFalse(ZmanType.TZAIS in types)
        assertEquals(ZmanType.HAVDALAH, types.last())
    }

    @Test
    fun weekdayMainListEndsWithNightfall() {
        val types = buildZmanimUiState(Cities.JERUSALEM, wednesday).zmanim.map { it.type }
        assertEquals(
            listOf(
                ZmanType.ALOS_HASHACHAR, ZmanType.SUNRISE, ZmanType.SOF_ZMAN_SHMA, ZmanType.CHATZOS,
                ZmanType.SUNSET, ZmanType.TZAIS,
            ),
            types,
        )
    }

    @Test
    fun showAllGivesEveryZmanInTimeOrder() {
        val state = buildZmanimUiState(Cities.JERUSALEM, shabbat, showAllZmanim = true)
        assertEquals(ZmanimCalculator(Cities.JERUSALEM).zmanimFor(shabbat), state.zmanim)
        assertTrue(state.showAllZmanim)
    }

    @Test
    fun zmanimAreForTheGivenDateInTheCitysTimeZone() {
        val state = buildZmanimUiState(Cities.LOS_ANGELES, date, showAllZmanim = true)
        assertTrue(state.zmanim.isNotEmpty())
        for (zman in state.zmanim) {
            assertEquals(date, zman.time.toLocalDate())
            assertEquals(Cities.LOS_ANGELES.zoneId, zman.time.zone)
        }
    }
}
