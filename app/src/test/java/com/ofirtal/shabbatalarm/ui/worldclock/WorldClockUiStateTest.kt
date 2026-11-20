package com.ofirtal.shabbatalarm.ui.worldclock

import com.ofirtal.shabbatalarm.location.WorldClockCities
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class WorldClockUiStateTest {

    private val israel = ZoneId.of("Asia/Jerusalem")
    private val now = Instant.parse("2026-11-20T10:00:00Z")
    private val newYork = WorldClockCities.byId("new_york")!!
    private val london = WorldClockCities.byId("london")!!

    @Test
    fun citiesKeepTheUsersOrder() {
        val state = buildWorldClockUiState(now, israel, listOf(london, newYork))
        assertEquals(listOf(london, newYork), state.cities.map { it.city })
    }

    @Test
    fun citiesToAddLeavesOutChosenCities() {
        val state = buildWorldClockUiState(now, israel, listOf(newYork))
        assertFalse(newYork in state.citiesToAdd)
        assertTrue(london in state.citiesToAdd)
        assertEquals(WorldClockCities.ALL.size - 1, state.citiesToAdd.size)
    }

    @Test
    fun phoneTimeIsInThePhonesZone() {
        val state = buildWorldClockUiState(now, israel, emptyList())
        assertEquals(israel, state.phoneTime.zone)
    }

    @Test
    fun tickerGivesTheCurrentTimeRightAway() = runBlocking {
        val before = Instant.now()
        val first = minuteTicker().first()
        assertFalse(first.isBefore(before))
    }
}
