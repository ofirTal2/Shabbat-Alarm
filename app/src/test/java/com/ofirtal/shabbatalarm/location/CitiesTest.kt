package com.ofirtal.shabbatalarm.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CitiesTest {

    @Test
    fun idsAreUnique() {
        val ids = Cities.ALL.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun israeliCitiesAreMarkedInIsraelAndOthersAreNot() {
        assertTrue(Cities.ISRAEL.all { it.inIsrael })
        assertTrue(Cities.ABROAD.none { it.inIsrael })
    }

    @Test
    fun coordinatesAreValid() {
        for (city in Cities.ALL) {
            assertTrue("${city.id} latitude", city.latitude in -90.0..90.0)
            assertTrue("${city.id} longitude", city.longitude in -180.0..180.0)
        }
    }

    @Test
    fun candleLightingMinutesAreReasonable() {
        for (city in Cities.ALL) {
            assertTrue("${city.id} candle lighting", city.candleLightingMinutes in 15..45)
        }
    }

    @Test
    fun byIdFindsCitiesAndReturnsNullForUnknownIds() {
        assertEquals(Cities.NEW_YORK, Cities.byId("new_york"))
        assertNull(Cities.byId("atlantis"))
    }
}
