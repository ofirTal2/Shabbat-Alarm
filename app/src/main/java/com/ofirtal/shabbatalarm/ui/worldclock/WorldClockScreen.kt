package com.ofirtal.shabbatalarm.ui.worldclock

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ofirtal.shabbatalarm.R
import com.ofirtal.shabbatalarm.location.WorldClockCities
import com.ofirtal.shabbatalarm.location.WorldClockCity
import com.ofirtal.shabbatalarm.ui.common.formatLongDate
import com.ofirtal.shabbatalarm.ui.common.formatTime
import com.ofirtal.shabbatalarm.ui.theme.ShabbatAlarmTheme
import com.ofirtal.shabbatalarm.worldclock.CityTime
import com.ofirtal.shabbatalarm.worldclock.DayDifference
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

/** How long the "City removed · Undo" message stays: 5 seconds. */
private const val UNDO_MESSAGE_MILLIS = 5_000L

/** The World Clock tab. Gets its data from [WorldClockViewModel] and passes it to [WorldClockContent]. */
@Composable
fun WorldClockScreen(
    modifier: Modifier = Modifier,
    viewModel: WorldClockViewModel = viewModel(factory = WorldClockViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    uiState?.let { state ->
        WorldClockContent(
            state = state,
            onAddCity = viewModel::addCity,
            onRemoveCity = viewModel::removeCity,
            onRestoreCity = viewModel::restoreCity,
            modifier = modifier,
        )
    }
}

/**
 * Draws the World Clock screen from a ready state. No ViewModel, so it works in a @Preview.
 *
 * @param onRestoreCity Called by "Undo" with the city and the position it was removed from.
 */
@Composable
fun WorldClockContent(
    state: WorldClockUiState,
    onAddCity: (WorldClockCity) -> Unit,
    onRemoveCity: (WorldClockCity) -> Unit,
    onRestoreCity: (WorldClockCity, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    // The small message bar at the bottom ("London removed · Undo").
    val snackbarHostState = remember { SnackbarHostState() }
    // Showing a snackbar waits for the user, so it runs in a coroutine.
    val scope = rememberCoroutineScope()

    // Texts are read here, because stringResource only works inside @Composable code.
    val undoLabel = stringResource(R.string.world_clock_undo)
    val removedMessages = state.cities.associate { cityTime ->
        cityTime.city to stringResource(R.string.world_clock_city_removed, stringResource(cityTime.city.nameRes))
    }

    fun removeWithUndo(city: WorldClockCity, position: Int) {
        onRemoveCity(city)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss() // only one message at a time
            // The built-in lengths are 4 seconds (Short) or 10 (Long), so for 5 seconds
            // we show it with no time limit and close it ourselves after 5 seconds.
            val timer = launch {
                delay(UNDO_MESSAGE_MILLIS)
                snackbarHostState.currentSnackbarData?.dismiss()
            }
            val result = snackbarHostState.showSnackbar(
                message = removedMessages.getValue(city),
                actionLabel = undoLabel,
                duration = SnackbarDuration.Indefinite,
            )
            // The message is gone (Undo tapped, or the 5 seconds passed): stop the timer.
            // Important, so an old timer never closes a newer message.
            timer.cancel()
            if (result == SnackbarResult.ActionPerformed) {
                onRestoreCity(city, position)
            }
        }
    }

    if (showAddSheet) {
        AddCitySheet(
            citiesToAdd = state.citiesToAdd,
            onCitySelected = { city ->
                onAddCity(city)
                showAddSheet = false
            },
            onDismiss = { showAddSheet = false },
        )
    }

    // Box = layers on top of each other: the list, then the + button and messages above it.
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // Space at the bottom so the + button never covers the last city.
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            item {
                PhoneTimeHeader(state)
            }
            if (state.cities.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.world_clock_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            itemsIndexed(state.cities, key = { _, cityTime -> cityTime.city.id }) { index, cityTime ->
                SwipeToRemove(
                    onRemove = { removeWithUndo(cityTime.city, index) },
                    modifier = Modifier.animateItem(),
                ) {
                    CityTimeRow(cityTime)
                }
                HorizontalDivider()
            }
        }

        FloatingActionButton(
            onClick = { showAddSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = stringResource(R.string.world_clock_add_city),
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp), // above the + button
        )
    }
}

/** The phone's own time and date, big, at the top. */
@Composable
private fun PhoneTimeHeader(state: WorldClockUiState) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = stringResource(R.string.world_clock_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = formatTime(state.phoneTime),
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = formatLongDate(state.phoneTime.toLocalDate()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Wraps a row so it can be swiped toward the start (left in English, right in Hebrew)
 * to remove it. A red background with a trash can shows while swiping.
 */
@Composable
private fun SwipeToRemove(
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // Plain `remember`, not rememberSwipeToDismissBoxState() (which uses rememberSaveable).
    // The saveable version remembered "this row was swiped away", so when the same city
    // was added back (or restored by Undo) it removed itself again right away.
    val positionalThreshold = SwipeToDismissBoxDefaults.positionalThreshold
    val swipeState = remember {
        SwipeToDismissBoxState(SwipeToDismissBoxValue.Settled, positionalThreshold)
    }
    val removeLabel = stringResource(R.string.world_clock_remove_city)

    SwipeToDismissBox(
        state = swipeState,
        // Only "end to start" (right → left in English). Swiping the other way does nothing.
        enableDismissFromStartToEnd = false,
        onDismiss = { onRemove() },
        backgroundContent = {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 24.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
        // Screen readers can't swipe, so they get a "Remove" action instead.
        modifier = modifier.semantics {
            customActions = listOf(CustomAccessibilityAction(removeLabel) { onRemove(); true })
        },
    ) {
        // Surface = a plain background, so the red layer only shows where the row moved away.
        Surface { content() }
    }
}

@Composable
private fun CityTimeRow(cityTime: CityTime) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(cityTime.city.nameRes),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = differenceText(cityTime),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = formatTime(cityTime.time),
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}

/** e.g. "Today, 7 hrs behind" or "Tomorrow, 3 hrs 30 min ahead". */
@Composable
private fun differenceText(cityTime: CityTime): String {
    val day = stringResource(
        when (cityTime.day) {
            DayDifference.YESTERDAY -> R.string.world_clock_yesterday
            DayDifference.TODAY -> R.string.world_clock_today
            DayDifference.TOMORROW -> R.string.world_clock_tomorrow
        },
    )
    val minutes = cityTime.minutesAhead
    val difference = when {
        minutes == 0 -> stringResource(R.string.world_clock_same_time)
        minutes > 0 -> stringResource(R.string.world_clock_ahead, amountOfTime(minutes))
        else -> stringResource(R.string.world_clock_behind, amountOfTime(-minutes))
    }
    return stringResource(R.string.world_clock_day_and_difference, day, difference)
}

/** e.g. 420 → "7 hrs", 60 → "1 hr", 210 → "3 hrs 30 min", 30 → "30 min". */
@Composable
private fun amountOfTime(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    // pluralStringResource picks "hr" or "hrs" depending on the number.
    val hoursText = pluralStringResource(R.plurals.world_clock_hours, hours, hours)
    return when {
        minutes == 0 -> hoursText
        hours == 0 -> stringResource(R.string.world_clock_minutes, minutes)
        else -> stringResource(R.string.world_clock_hours_and_minutes, hoursText, minutes)
    }
}

/** A panel from the bottom with the cities not yet added, grouped by region. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCitySheet(
    citiesToAdd: List<WorldClockCity>,
    onCitySelected: (WorldClockCity) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(modifier = Modifier.navigationBarsPadding()) {
            item {
                Text(
                    text = stringResource(R.string.world_clock_add_city),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }
            if (citiesToAdd.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.world_clock_all_added),
                        modifier = Modifier.padding(24.dp),
                    )
                }
            }
            // groupBy keeps the order of the list, so regions appear in order.
            citiesToAdd.groupBy { it.region }.forEach { (region, cities) ->
                item(key = region.name) {
                    Text(
                        text = stringResource(region.titleRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 4.dp),
                    )
                }
                cities.forEach { city ->
                    item(key = city.id) {
                        Text(
                            text = stringResource(city.nameRes),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCitySelected(city) }
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 700)
@Composable
private fun WorldClockContentPreview() {
    ShabbatAlarmTheme {
        WorldClockContent(
            state = buildWorldClockUiState(
                now = Instant.parse("2026-11-20T05:12:00Z"),
                phoneZone = ZoneId.of("Asia/Jerusalem"),
                chosenCities = listOf("new_york", "london", "mumbai", "tokyo").mapNotNull(WorldClockCities::byId),
            ),
            onAddCity = {},
            onRemoveCity = {},
            onRestoreCity = { _, _ -> },
        )
    }
}
