package com.ofirtal.shabbatalarm.location

import androidx.annotation.StringRes
import com.ofirtal.shabbatalarm.R
import java.time.ZoneId

/** Groups for the "Add city" list. */
enum class WorldRegion(@StringRes val titleRes: Int) {
    ISRAEL(R.string.region_israel),
    AMERICA(R.string.region_america),
    EUROPE(R.string.region_europe),
    ASIA_PACIFIC(R.string.region_asia_pacific),
    AFRICA(R.string.region_africa),
}

/**
 * A city for the World Clock. Simpler than [City]: only a name and a time zone.
 *
 * @property id A fixed name we save in settings. Never change it, or saved lists lose the city.
 */
data class WorldClockCity(
    val id: String,
    @StringRes val nameRes: Int,
    val zoneId: ZoneId,
    val region: WorldRegion,
)

/** All the World Clock cities, grouped by region. */
object WorldClockCities {

    val ALL: List<WorldClockCity> = listOf(
        city("jerusalem", R.string.city_jerusalem, "Asia/Jerusalem", WorldRegion.ISRAEL),

        city("new_york", R.string.city_new_york, "America/New_York", WorldRegion.AMERICA),
        city("los_angeles", R.string.city_los_angeles, "America/Los_Angeles", WorldRegion.AMERICA),
        city("chicago", R.string.city_chicago, "America/Chicago", WorldRegion.AMERICA),
        city("miami", R.string.city_miami, "America/New_York", WorldRegion.AMERICA),
        city("toronto", R.string.city_toronto, "America/Toronto", WorldRegion.AMERICA),
        city("mexico_city", R.string.city_mexico_city, "America/Mexico_City", WorldRegion.AMERICA),
        city("sao_paulo", R.string.city_sao_paulo, "America/Sao_Paulo", WorldRegion.AMERICA),
        city("buenos_aires", R.string.city_buenos_aires, "America/Argentina/Buenos_Aires", WorldRegion.AMERICA),

        city("london", R.string.city_london, "Europe/London", WorldRegion.EUROPE),
        city("paris", R.string.city_paris, "Europe/Paris", WorldRegion.EUROPE),
        city("berlin", R.string.city_berlin, "Europe/Berlin", WorldRegion.EUROPE),
        city("rome", R.string.city_rome, "Europe/Rome", WorldRegion.EUROPE),
        city("madrid", R.string.city_madrid, "Europe/Madrid", WorldRegion.EUROPE),
        city("amsterdam", R.string.city_amsterdam, "Europe/Amsterdam", WorldRegion.EUROPE),
        city("brussels", R.string.city_brussels, "Europe/Brussels", WorldRegion.EUROPE),
        city("moscow", R.string.city_moscow, "Europe/Moscow", WorldRegion.EUROPE),
        // "Europe/Kiev", not the newer "Europe/Kyiv": older phones only know the old name.
        city("kyiv", R.string.city_kyiv, "Europe/Kiev", WorldRegion.EUROPE),

        city("dubai", R.string.city_dubai, "Asia/Dubai", WorldRegion.ASIA_PACIFIC),
        city("mumbai", R.string.city_mumbai, "Asia/Kolkata", WorldRegion.ASIA_PACIFIC),
        city("bangkok", R.string.city_bangkok, "Asia/Bangkok", WorldRegion.ASIA_PACIFIC),
        city("hong_kong", R.string.city_hong_kong, "Asia/Hong_Kong", WorldRegion.ASIA_PACIFIC),
        city("tokyo", R.string.city_tokyo, "Asia/Tokyo", WorldRegion.ASIA_PACIFIC),
        city("sydney", R.string.city_sydney, "Australia/Sydney", WorldRegion.ASIA_PACIFIC),

        city("johannesburg", R.string.city_johannesburg, "Africa/Johannesburg", WorldRegion.AFRICA),
        city("cairo", R.string.city_cairo, "Africa/Cairo", WorldRegion.AFRICA),
    )

    /** The cities shown the first time the app opens, before the user changes the list. */
    val DEFAULT_IDS = listOf("new_york", "london")

    fun byId(id: String): WorldClockCity? = ALL.find { it.id == id }

    private fun city(id: String, @StringRes nameRes: Int, zone: String, region: WorldRegion) =
        WorldClockCity(id, nameRes, ZoneId.of(zone), region)
}
