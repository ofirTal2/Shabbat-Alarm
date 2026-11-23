package com.ofirtal.shabbatalarm.ui.common

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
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

/**
 * The user's saved clock format, available to every screen without passing it around.
 * true = 24h, false = 12h, null = not chosen.
 */
val LocalUse24Hour = compositionLocalOf<Boolean?> { null }

/** Whether to show 24-hour time: the user's choice, or the phone's setting if they didn't choose. */
@Composable
fun is24HourClock(): Boolean =
    LocalUse24Hour.current ?: DateFormat.is24HourFormat(LocalContext.current)

/** The time as text, in the chosen 12-hour or 24-hour format. e.g. "4:37 PM" or "16:37". */
@Composable
fun formatTime(time: TemporalAccessor): String {
    val locale = LocalConfiguration.current.locales[0]
    // "Hm" = hours and minutes (24h), "hma" = hours, minutes, AM/PM (12h).
    // getBestDateTimePattern puts them in the right order for the language.
    val pattern = DateFormat.getBestDateTimePattern(locale, if (is24HourClock()) "Hm" else "hma")
    return DateTimeFormatter.ofPattern(pattern, locale).format(time)
}

/** e.g. "Friday, November 20, 2026", in the phone's language. */
@Composable
fun formatLongDate(date: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    return date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
}
