package com.ofirtal.shabbatalarm.location

import androidx.annotation.StringRes
import com.kosherjava.zmanim.util.GeoLocation
import com.ofirtal.shabbatalarm.R
import java.time.ZoneId

/**
 * A city the user can pick for zmanim.
 *
 * @property id A fixed name we save in settings. Never change it, or saved choices are lost.
 * @property inIsrael Outside Israel, holidays have a second day (yom tov sheni).
 * @property candleLightingMinutes How many minutes before sunset candles are lit in this city.
 */
data class City(
    val id: String,
    @StringRes val nameRes: Int,
    val latitude: Double,
    val longitude: Double,
    val zoneId: ZoneId,
    val inIsrael: Boolean,
    val candleLightingMinutes: Int,
) {
    /** The location in the form KosherJava needs. */
    fun toGeoLocation() = GeoLocation(id, latitude, longitude, zoneId)
}

/** All the built-in cities. */
object Cities {
    private val ISRAEL_ZONE = ZoneId.of("Asia/Jerusalem")

    val JERUSALEM = City("jerusalem", R.string.city_jerusalem, 31.7780, 35.2354, ISRAEL_ZONE, inIsrael = true, candleLightingMinutes = 40)
    val TEL_AVIV = City("tel_aviv", R.string.city_tel_aviv, 32.0853, 34.7818, ISRAEL_ZONE, inIsrael = true, candleLightingMinutes = 20)
    val HAIFA = City("haifa", R.string.city_haifa, 32.7940, 34.9896, ISRAEL_ZONE, inIsrael = true, candleLightingMinutes = 30)
    val BEER_SHEVA = City("beer_sheva", R.string.city_beer_sheva, 31.2518, 34.7913, ISRAEL_ZONE, inIsrael = true, candleLightingMinutes = 20)

    val NEW_YORK = abroad("new_york", R.string.city_new_york, 40.7128, -74.0060, "America/New_York")
    val LOS_ANGELES = abroad("los_angeles", R.string.city_los_angeles, 34.0522, -118.2437, "America/Los_Angeles")
    val MIAMI = abroad("miami", R.string.city_miami, 25.7617, -80.1918, "America/New_York")
    val LONDON = abroad("london", R.string.city_london, 51.5074, -0.1278, "Europe/London")
    val PARIS = abroad("paris", R.string.city_paris, 48.8566, 2.3522, "Europe/Paris")
    val ANTWERP = abroad("antwerp", R.string.city_antwerp, 51.2194, 4.4025, "Europe/Brussels")
    val BRUSSELS = abroad("brussels", R.string.city_brussels, 50.8503, 4.3517, "Europe/Brussels")
    val BUENOS_AIRES = abroad("buenos_aires", R.string.city_buenos_aires, -34.6037, -58.3816, "America/Argentina/Buenos_Aires")

    val ISRAEL = listOf(JERUSALEM, TEL_AVIV, HAIFA, BEER_SHEVA)
    val ABROAD = listOf(NEW_YORK, LOS_ANGELES, MIAMI, LONDON, PARIS, ANTWERP, BRUSSELS, BUENOS_AIRES)
    val ALL = ISRAEL + ABROAD

    /** The city shown before the user picks one. */
    val DEFAULT = JERUSALEM

    /** Finds a city by its saved id. Returns null if no city has that id. */
    fun byId(id: String): City? = ALL.find { it.id == id }

    /** Shortcut for cities outside Israel, which mostly light candles 18 minutes before sunset. */
    private fun abroad(id: String, @StringRes nameRes: Int, latitude: Double, longitude: Double, zone: String) =
        City(id, nameRes, latitude, longitude, ZoneId.of(zone), inIsrael = false, candleLightingMinutes = 18)
}
