package com.ofirtal.shabbatalarm.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldClockCitiesTest {

    @Test
    fun idsAreUnique() {
        val ids = WorldClockCities.ALL.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun defaultCitiesExist() {
        for (id in WorldClockCities.DEFAULT_IDS) {
            assertNotNull("default city $id", WorldClockCities.byId(id))
        }
    }

    @Test
    fun everyRegionHasCities() {
        for (region in WorldRegion.entries) {
            assertTrue("$region is empty", WorldClockCities.ALL.any { it.region == region })
        }
    }

    @Test
    fun byIdReturnsNullForUnknownIds() {
        assertNull(WorldClockCities.byId("atlantis"))
    }
}
