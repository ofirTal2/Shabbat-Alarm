package com.ofirtal.shabbatalarm.alarm

import com.ofirtal.shabbatalarm.location.City
import com.ofirtal.shabbatalarm.zmanim.Zman
import com.ofirtal.shabbatalarm.zmanim.ZmanType
import com.ofirtal.shabbatalarm.zmanim.ZmanimCalculator
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/**
 * A quick-pick button in the alarm panel, e.g. "Sunrise, 6:13 AM".
 *
 * @property day The day this zman falls on. Tells "Shabbat ends" from "Holiday ends".
 */
data class ZmanShortcut(val type: ZmanType, val time: LocalTime, val day: DayOfWeek)

/** Offered every day: the next time each one happens. */
private val DAILY_SHORTCUTS = listOf(
    ZmanType.SUNRISE,
    ZmanType.SOF_ZMAN_SHMA,
    ZmanType.SOF_ZMAN_TFILA,
)

/**
 * The quick picks for right now:
 * - Every day: Sunrise, Latest Shema, Latest Shacharit (today if still ahead, otherwise tomorrow)
 * - Before Shabbat or a holiday: also Candle lighting, until it passes
 * - During Shabbat or a holiday: also Shabbat ends / Holiday ends
 *
 * Times are in the phone's time zone, because alarms ring by the phone's clock.
 */
fun zmanShortcuts(city: City, now: Instant, phoneZone: ZoneId): List<ZmanShortcut> {
    val calculator = ZmanimCalculator(city)
    val todayDate = now.atZone(city.zoneId).toLocalDate()
    val today = calculator.zmanimFor(todayDate)
    val tomorrow = calculator.zmanimFor(todayDate.plusDays(1))

    fun List<Zman>.nextOf(type: ZmanType): Zman? =
        firstOrNull { it.type == type && it.displayTime.toInstant().isAfter(now) }

    val daily = DAILY_SHORTCUTS.mapNotNull { type -> (today + tomorrow).nextOf(type) }
    val candleLighting = today.nextOf(ZmanType.CANDLE_LIGHTING)

    // Friday night is already Shabbat, so its end is tomorrow's date.
    val candlesAlreadyLit = today.any {
        it.type == ZmanType.CANDLE_LIGHTING && !it.displayTime.toInstant().isAfter(now)
    }
    val end = today.nextOf(ZmanType.HAVDALAH)
        ?: if (candlesAlreadyLit) tomorrow.nextOf(ZmanType.HAVDALAH) else null

    return (daily + listOfNotNull(candleLighting, end)).map { zman ->
        val phoneTime = zman.displayTime.withZoneSameInstant(phoneZone)
        ZmanShortcut(zman.type, phoneTime.toLocalTime(), zman.time.dayOfWeek)
    }
}
