package com.ofirtal.shabbatalarm.zmanim

import com.kosherjava.zmanim.ZmanimCalendar
import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar
import com.kosherjava.zmanim.util.GeoLocation
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** The zmanim we show, in the order they happen during the day. */
enum class ZmanType {
    ALOS_HASHACHAR,
    SUNRISE,
    SOF_ZMAN_SHMA,
    SOF_ZMAN_TFILA,
    CHATZOS,
    MINCHA_GEDOLA,
    MINCHA_KETANA,
    PLAG_HAMINCHA,
    CANDLE_LIGHTING,
    SUNSET,
    TZAIS,
    HAVDALAH,
}

/** One zman on a given day, e.g. "Sunrise at 06:15". */
data class Zman(val type: ZmanType, val time: ZonedDateTime)

/** Places we can calculate zmanim for. For now only Jerusalem; GPS comes later. */
object Locations {
    val JERUSALEM = GeoLocation(
        "Jerusalem",
        31.778,     // latitude
        35.2354,    // longitude
        754.0,      // elevation in meters
        ZoneId.of("Asia/Jerusalem"),
    )
}

/**
 * Calculates the zmanim for one day, using KosherJava.
 *
 * Plain Kotlin with no Android code, so it can be tested with normal JUnit tests.
 * Shema and Tefila use the opinion of the GRA.
 */
class ZmanimCalculator(
    private val location: GeoLocation = Locations.JERUSALEM,
    private val inIsrael: Boolean = true,
    // Jerusalem custom is 40 minutes before sunset; most other places use 18.
    private val candleLightingMinutes: Double = 40.0,
) {

    fun zmanimFor(date: LocalDate): List<Zman> {
        val calendar = ZmanimCalendar(location).apply {
            localDate = date
            candleLightingOffset = candleLightingMinutes
        }
        val jewishCalendar = JewishCalendar(date).apply { inIsrael = this@ZmanimCalculator.inIsrael }

        // Candle lighting before sunset only on a regular day before Shabbat/Yom Tov.
        // (When Yom Tov is followed by Shabbat or the other way around,
        // lighting is from an existing flame at a different time. Not handled yet.)
        val showCandleLighting = jewishCalendar.hasCandleLighting() && !jewishCalendar.isAssurBemelacha
        // Havdalah on the last day of Shabbat/Yom Tov.
        val showHavdalah = jewishCalendar.isAssurBemelacha && !jewishCalendar.isTomorrowShabbosOrYomTov
        // Tzais (nightfall) is also the time for Havdalah.
        val tzais = calendar.tzaisGeonim8Point5Degrees

        // Some zmanim can be missing (null), e.g. near the poles, so we skip those.
        return listOfNotNull(
            zman(ZmanType.ALOS_HASHACHAR, calendar.alos16Point1Degrees),
            // Sea level, like the GRA zmanim and candle lighting, so they all match.
            zman(ZmanType.SUNRISE, calendar.seaLevelSunrise),
            zman(ZmanType.SOF_ZMAN_SHMA, calendar.sofZmanShmaGRA),
            zman(ZmanType.SOF_ZMAN_TFILA, calendar.sofZmanTfilaGRA),
            zman(ZmanType.CHATZOS, calendar.chatzosHayom),
            zman(ZmanType.MINCHA_GEDOLA, calendar.minchaGedolaGRA),
            zman(ZmanType.MINCHA_KETANA, calendar.minchaKetanaGRA),
            zman(ZmanType.PLAG_HAMINCHA, calendar.plagHaminchaGRA),
            if (showCandleLighting) zman(ZmanType.CANDLE_LIGHTING, calendar.candleLighting) else null,
            zman(ZmanType.SUNSET, calendar.seaLevelSunset),
            zman(ZmanType.TZAIS, tzais),
            if (showHavdalah) zman(ZmanType.HAVDALAH, tzais) else null,
        )
    }

    /** Turns KosherJava's Instant (a moment in time) into a local time in our time zone. */
    private fun zman(type: ZmanType, instant: Instant?): Zman? =
        instant?.let { Zman(type, it.atZone(location.zoneId)) }
}
