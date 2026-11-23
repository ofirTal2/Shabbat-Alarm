package com.ofirtal.shabbatalarm.ui.common

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.TemporalAccessor

/*
 * Time and date formatting shared by all screens,
 * so every tab shows times the same way.
 */

/** The time as text, in 24-hour or 12-hour format, following the phone's setting. e.g. "4:37 PM". */
@Composable
fun formatTime(time: TemporalAccessor): String {
    val locale = LocalConfiguration.current.locales[0]
    val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    // "Hm" = hours and minutes (24h), "hma" = hours, minutes, AM/PM (12h).
    // getBestDateTimePattern puts them in the right order for the language.
    val pattern = DateFormat.getBestDateTimePattern(locale, if (is24Hour) "Hm" else "hma")
    return DateTimeFormatter.ofPattern(pattern, locale).format(time)
}

/** e.g. "Friday, November 20, 2026", in the phone's language. */
@Composable
fun formatLongDate(date: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    return date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
}
