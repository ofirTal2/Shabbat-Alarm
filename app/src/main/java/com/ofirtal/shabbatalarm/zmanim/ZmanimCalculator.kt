package com.ofirtal.shabbatalarm.zmanim

import com.kosherjava.zmanim.ZmanimCalendar
import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar
import com.kosherjava.zmanim.util.GeoLocation
import com.ofirtal.shabbatalarm.location.Cities
import com.ofirtal.shabbatalarm.location.City
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

/**
 * The zmanim we show, in the order they happen during the day.
 *
 * @property roundUp How to round to whole minutes, to be on the safe side:
 * "earliest" times (you may start from then) round up, "latest" times (do it by then) round down.
 */
enum class ZmanType(val roundUp: Boolean) {
    ALOS_HASHACHAR(roundUp = true),
    SUNRISE(roundUp = true),
    SOF_ZMAN_SHMA(roundUp = false),
    SOF_ZMAN_TFILA(roundUp = false),
    CHATZOS(roundUp = false),
    MINCHA_GEDOLA(roundUp = true),
    MINCHA_KETANA(roundUp = true),
    PLAG_HAMINCHA(roundUp = true),
    CANDLE_LIGHTING(roundUp = false),
    SUNSET(roundUp = false),
    TZAIS(roundUp = true),
    HAVDALAH(roundUp = true),
}

/** One zman on a given day, e.g. "Sunrise at 06:15". */
data class Zman(val type: ZmanType, val time: ZonedDateTime) {
    /** The time rounded to a whole minute, the safe way for this zman. Use this for display. */
    val displayTime: ZonedDateTime
        get() = time.roundToMinute(up = type.roundUp)
}

/** Rounds to a whole minute. A time that is already exact (seconds = 0) stays the same. */
fun ZonedDateTime.roundToMinute(up: Boolean): ZonedDateTime {
    val truncated = truncatedTo(ChronoUnit.MINUTES)
    return if (up && truncated != this) truncated.plusMinutes(1) else truncated
}

/**
 * Calculates the zmanim for one day in one city, using KosherJava.
 *
 * Plain Kotlin with no Android code, so it can be tested with normal JUnit tests.
 * Shema and Tefila use the opinion of the GRA.
 *
 * @param candleLightingMinutes Defaults to the city's custom. Lets a future setting override it.
 */
class ZmanimCalculator(
    private val city: City = Cities.DEFAULT,
    private val candleLightingMinutes: Int = city.candleLightingMinutes,
) {
    private val location: GeoLocation = city.toGeoLocation()

    fun zmanimFor(date: LocalDate): List<Zman> {
        val calendar = ZmanimCalendar(location).apply {
            localDate = date
            candleLightingOffset = candleLightingMinutes.toDouble()
        }
        // inIsrael decides if holidays have a second day.
        val jewishCalendar = JewishCalendar(date).apply { inIsrael = city.inIsrael }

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
