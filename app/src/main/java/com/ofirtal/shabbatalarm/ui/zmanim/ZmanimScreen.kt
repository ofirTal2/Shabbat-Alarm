package com.ofirtal.shabbatalarm.ui.zmanim

import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kosherjava.zmanim.hebrewcalendar.HebrewDateFormatter
import com.kosherjava.zmanim.hebrewcalendar.JewishDate
import com.ofirtal.shabbatalarm.R
import com.ofirtal.shabbatalarm.location.Cities
import com.ofirtal.shabbatalarm.location.City
import com.ofirtal.shabbatalarm.ui.theme.ShabbatAlarmTheme
import com.ofirtal.shabbatalarm.zmanim.Zman
import com.ofirtal.shabbatalarm.zmanim.ZmanType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * The Zmanim tab. Gets its data from [ZmanimViewModel] and passes it to [ZmanimContent].
 */
@Composable
fun ZmanimScreen(
    modifier: Modifier = Modifier,
    viewModel: ZmanimViewModel = viewModel(factory = ZmanimViewModel.Factory),
) {
    // Reads the ViewModel's StateFlow. The screen redraws whenever it changes.
    // "WithLifecycle" = stops reading while the app is in the background.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // null for a split second while the saved city loads; show nothing until then.
    uiState?.let { state ->
        ZmanimContent(
            state = state,
            onShowAllZmanimChange = viewModel::setShowAllZmanim,
            onCitySelected = viewModel::selectCity,
            modifier = modifier,
        )
    }
}

/**
 * Draws the Zmanim screen from a ready state.
 * Has no ViewModel, so it can be shown in a @Preview.
 *
 * @param onShowAllZmanimChange Called with true for "Show all", false for "Show fewer".
 * @param onCitySelected Called when the user picks a city in the city picker.
 */
@Composable
fun ZmanimContent(
    state: ZmanimUiState,
    onShowAllZmanimChange: (Boolean) -> Unit,
    onCitySelected: (City) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Which zman's explanation is open (only one at a time). null = all closed.
    var openZman by rememberSaveable { mutableStateOf<ZmanType?>(null) }
    // Whether the city picker is open. Saveable, so it stays open when the phone rotates.
    var showCityPicker by rememberSaveable { mutableStateOf(false) }

    if (showCityPicker) {
        CityPickerSheet(
            selectedCity = state.city,
            onCitySelected = { city ->
                onCitySelected(city)
                showCityPicker = false
            },
            onDismiss = { showCityPicker = false },
        )
    }

    // LazyColumn = a scrolling list that only draws the rows visible on screen.
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            ZmanimHeader(state, onCityClick = { showCityPicker = true })
        }
        items(state.zmanim, key = { it.type }) { zman ->
            // animateItem = rows slide in and out when "Show all" changes.
            Column(Modifier.animateItem()) {
                ZmanRow(
                    zman = zman,
                    candleLightingMinutes = state.city.candleLightingMinutes,
                    isOpen = zman.type == openZman,
                    onClick = {
                        openZman = if (openZman == zman.type) null else zman.type
                    },
                )
                HorizontalDivider()
            }
        }
        item(key = "show_all_button") {
            TextButton(
                onClick = {
                    openZman = null // close any explanation, so a hidden row isn't left open
                    onShowAllZmanimChange(!state.showAllZmanim)
                },
                modifier = Modifier
                    .animateItem()
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            ) {
                Text(
                    stringResource(
                        if (state.showAllZmanim) R.string.zmanim_show_main else R.string.zmanim_show_all,
                    ),
                )
            }
        }
    }
}

@Composable
private fun ZmanimHeader(state: ZmanimUiState, onCityClick: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
        Text(
            text = stringResource(R.string.zmanim_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.zmanim_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        // The city name is a button: tap it to choose another city.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable(
                    onClickLabel = stringResource(R.string.zmanim_change_city),
                    onClick = onCityClick,
                )
                .padding(vertical = 4.dp),
        ) {
            Text(
                text = stringResource(state.city.nameRes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Icon(
                painter = painterResource(R.drawable.ic_expand_more),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = formatDate(state.date),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // On its own line: mixing Hebrew (right-to-left) and English (left-to-right)
        // on one line can put the words in a confusing order.
        Text(
            text = formatHebrewDate(state.date),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ZmanRow(
    zman: Zman,
    candleLightingMinutes: Int,
    isOpen: Boolean,
    onClick: () -> Unit,
) {
    // Turns the arrow upside down when open, with a short animation.
    val arrowRotation by animateFloatAsState(if (isOpen) 180f else 0f, label = "arrow")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(
                    if (isOpen) R.string.zmanim_hide_explanation else R.string.zmanim_show_explanation,
                ),
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(zman.nameRes()),
                style = MaterialTheme.typography.bodyLarge,
                // weight(1f) = take all the free space, pushing the time to the end of the row.
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatTime(zman),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_expand_more),
                contentDescription = null, // the row's click label already says what it does
                modifier = Modifier.rotate(arrowRotation),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Slides the explanation open and closed.
        AnimatedVisibility(visible = isOpen) {
            Text(
                text = zmanExplanation(zman.type, candleLightingMinutes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

/** The time as text, in 24-hour or 12-hour format, following the phone's setting. */
@Composable
private fun formatTime(zman: Zman): String {
    val locale = LocalConfiguration.current.locales[0]
    val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    // "Hm" = hours and minutes (24h), "hma" = hours, minutes, AM/PM (12h).
    // getBestDateTimePattern puts them in the right order for the language.
    val pattern = DateFormat.getBestDateTimePattern(locale, if (is24Hour) "Hm" else "hma")
    return zman.displayTime.format(DateTimeFormatter.ofPattern(pattern, locale))
}

/** e.g. "Friday, November 20, 2026", in the phone's language. */
@Composable
private fun formatDate(date: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    return date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
}

/**
 * The Hebrew date the way English Jewish calendars write it, e.g. "10 Kislev 5787".
 * (In the Hebrew version we'll use Hebrew letters instead: "י׳ כסלו תשפ״ז".)
 */
@Composable
private fun formatHebrewDate(date: LocalDate): String {
    val jewishDate = JewishDate(date)
    return stringResource(
        R.string.hebrew_date_format,
        jewishDate.jewishDayOfMonth,
        HebrewDateFormatter().formatMonth(jewishDate), // e.g. "Kislev", "Adar II"
        jewishDate.jewishYear,
    )
}

@StringRes
private fun Zman.nameRes(): Int = when (type) {
    ZmanType.ALOS_HASHACHAR -> R.string.zman_alos_name
    ZmanType.SUNRISE -> R.string.zman_sunrise_name
    ZmanType.SOF_ZMAN_SHMA -> R.string.zman_shma_name
    ZmanType.SOF_ZMAN_TFILA -> R.string.zman_tfila_name
    ZmanType.CHATZOS -> R.string.zman_chatzos_name
    ZmanType.MINCHA_GEDOLA -> R.string.zman_mincha_gedola_name
    ZmanType.MINCHA_KETANA -> R.string.zman_mincha_ketana_name
    ZmanType.PLAG_HAMINCHA -> R.string.zman_plag_name
    // Candles on Friday = Shabbat begins; on any other day it's a holiday (chag).
    ZmanType.CANDLE_LIGHTING ->
        if (time.dayOfWeek == DayOfWeek.FRIDAY) R.string.zman_candle_lighting_shabbat_name else R.string.zman_candle_lighting_holiday_name
    ZmanType.SUNSET -> R.string.zman_sunset_name
    ZmanType.TZAIS -> R.string.zman_tzais_name
    // Havdalah on Saturday = Shabbat ends; on any other day it's a holiday.
    ZmanType.HAVDALAH ->
        if (time.dayOfWeek == DayOfWeek.SATURDAY) R.string.zman_shabbat_ends_name else R.string.zman_holiday_ends_name
}

@Composable
private fun zmanExplanation(type: ZmanType, candleLightingMinutes: Int): String = when (type) {
    ZmanType.ALOS_HASHACHAR -> stringResource(R.string.zman_alos_explanation)
    ZmanType.SUNRISE -> stringResource(R.string.zman_sunrise_explanation)
    ZmanType.SOF_ZMAN_SHMA -> stringResource(R.string.zman_shma_explanation)
    ZmanType.SOF_ZMAN_TFILA -> stringResource(R.string.zman_tfila_explanation)
    ZmanType.CHATZOS -> stringResource(R.string.zman_chatzos_explanation)
    ZmanType.MINCHA_GEDOLA -> stringResource(R.string.zman_mincha_gedola_explanation)
    ZmanType.MINCHA_KETANA -> stringResource(R.string.zman_mincha_ketana_explanation)
    ZmanType.PLAG_HAMINCHA -> stringResource(R.string.zman_plag_explanation)
    // This one has a number inside: "...%1$d minutes before sunset..."
    ZmanType.CANDLE_LIGHTING -> stringResource(R.string.zman_candle_lighting_explanation, candleLightingMinutes)
    ZmanType.SUNSET -> stringResource(R.string.zman_sunset_explanation)
    ZmanType.TZAIS -> stringResource(R.string.zman_tzais_explanation)
    ZmanType.HAVDALAH -> stringResource(R.string.zman_havdalah_explanation)
}

@Preview(name = "Friday in Jerusalem (main)", showBackground = true, heightDp = 900)
@Composable
private fun ZmanimContentPreview() {
    ShabbatAlarmTheme {
        ZmanimContent(
            state = buildZmanimUiState(Cities.JERUSALEM, LocalDate.of(2026, 11, 20)),
            onShowAllZmanimChange = {},
            onCitySelected = {},
        )
    }
}

@Preview(name = "Friday in Jerusalem (all)", showBackground = true, heightDp = 1200)
@Composable
private fun ZmanimContentAllPreview() {
    ShabbatAlarmTheme {
        ZmanimContent(
            state = buildZmanimUiState(Cities.JERUSALEM, LocalDate.of(2026, 11, 20), showAllZmanim = true),
            onShowAllZmanimChange = {},
            onCitySelected = {},
        )
    }
}

@Preview(name = "Hebrew (RTL)", locale = "iw", showBackground = true, heightDp = 900)
@Composable
private fun ZmanimContentRtlPreview() {
    ShabbatAlarmTheme {
        ZmanimContent(
            state = buildZmanimUiState(Cities.JERUSALEM, LocalDate.of(2026, 11, 20)),
            onShowAllZmanimChange = {},
            onCitySelected = {},
        )
    }
}
