package com.ofirtal.shabbatalarm.ui.alarms

import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ofirtal.shabbatalarm.R
import com.ofirtal.shabbatalarm.ui.common.formatTime
import com.ofirtal.shabbatalarm.ui.common.is24HourClock
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.ceil

private val HOUR_SPACING = 56.dp
private val MINUTE_SPACING = 18.dp // wider = easier to land on an exact minute
private val AXIS_HEIGHT = 72.dp
private val DOT_SIZE = 10.dp
private val TALL_LINE = 28.dp
private val LINE_BOTTOM = 4.dp // space under the lines

/** How many times the numbers repeat, so the axis feels endless in both directions. */
private const val LOOPS = 1_000

/**
 * The time picker: the time in big numbers, with two axes under it.
 * Flick an axis and it spins, slows down, and stops exactly on a number.
 */
@Composable
fun AxisTimePicker(
    state: AlarmEditorState,
    onChange: ((AlarmEditorState) -> AlarmEditorState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val is24Hour = is24HourClock()
    val hourLabels = remember(locale, is24Hour) {
        val pattern = DateFormat.getBestDateTimePattern(locale, if (is24Hour) "HH" else "ha")
        val formatter = DateTimeFormatter.ofPattern(pattern, locale)
        List(24) { hour -> formatter.format(LocalTime.of(hour, 0)) }
    }

    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = formatTime(LocalTime.of(state.hour, state.minute)),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        // The axes read left to right like a ruler, even in Hebrew.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            TimeAxis(
                value = state.hour,
                count = 24,
                spacing = HOUR_SPACING,
                nameRes = R.string.alarm_hours,
                nextRes = R.string.alarm_hour_up,
                previousRes = R.string.alarm_hour_down,
                label = { hour -> hourLabels[hour] },
                selectedLabel = { hour -> hourLabels[hour] },
                isAccent = { false },
                isTall = { true },
                onValueChange = { hour -> onChange { it.copy(hour = hour) } },
                onStep = { steps -> onChange { it.copy(hour = (it.hour + steps).mod(24)) } },
            )
            TimeAxis(
                value = state.minute,
                count = 60,
                spacing = MINUTE_SPACING,
                nameRes = R.string.alarm_minutes,
                nextRes = R.string.alarm_minute_up,
                previousRes = R.string.alarm_minute_down,
                label = { minute -> if (minute % 5 == 0) "%02d".format(locale, minute) else null },
                selectedLabel = { minute -> "%02d".format(locale, minute) },
                isAccent = { minute -> minute % 5 == 0 }, // every 5 minutes is red
                isTall = { minute -> minute % 5 == 0 },
                onValueChange = { minute -> onChange { it.copy(minute = minute) } },
                onStep = { steps -> onChange { it.copy(minute = (it.minute + steps).mod(60)) } },
            )
        }
    }
}

/**
 * One endless horizontal axis.
 *
 * @param onValueChange The user spun the axis to this value.
 * @param onStep The mouse wheel or a screen reader moved it by this many steps.
 */
@Composable
private fun TimeAxis(
    value: Int,
    count: Int,
    spacing: Dp,
    @StringRes nameRes: Int,
    @StringRes nextRes: Int,
    @StringRes previousRes: Int,
    label: (Int) -> String?,
    selectedLabel: (Int) -> String,
    isAccent: (Int) -> Boolean,
    isTall: (Int) -> Boolean,
    onValueChange: (Int) -> Unit,
    onStep: (Int) -> Unit,
) {
    val currentOnStep by rememberUpdatedState(onStep)
    val haptics = LocalHapticFeedback.current
    val name = stringResource(nameRes)
    val nextLabel = stringResource(nextRes)
    val previousLabel = stringResource(previousRes)
    val valueText = label(value) ?: value.toString()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(AXIS_HEIGHT)
            // Android's Back gesture starts at the screen edge: don't let it steal our swipe.
            .systemGestureExclusion()
            // Mouse wheel: exactly one step per click.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (event.type == PointerEventType.Scroll) {
                            val delta = event.changes.first().scrollDelta
                            val scroll = if (delta.y != 0f) delta.y else delta.x
                            if (scroll != 0f) currentOnStep(if (scroll < 0) 1 else -1)
                            event.changes.forEach { it.consume() }
                        }
                    }
                }
            }
            // Screen readers can't flick, so they get "next" and "previous" actions.
            .clearAndSetSemantics {
                contentDescription = name
                stateDescription = valueText
                customActions = listOf(
                    CustomAccessibilityAction(nextLabel) { onStep(1); true },
                    CustomAccessibilityAction(previousLabel) { onStep(-1); true },
                )
            },
    ) {
        val density = LocalDensity.current
        val itemPixels = with(density) { spacing.roundToPx() }
        val widthPixels = constraints.maxWidth

        /** The scroll position that puts this item exactly under the indicator. */
        fun positionOf(index: Int): Pair<Int, Int> {
            val centerOffset = (widthPixels - itemPixels) / 2
            val itemsBefore = ceil(centerOffset.toDouble() / itemPixels).toInt()
            return (index - itemsBefore) to (itemsBefore * itemPixels - centerOffset)
        }

        val listState = remember(widthPixels) {
            val (first, offset) = positionOf(count * (LOOPS / 2) + value)
            LazyListState(first, offset)
        }
        val centerIndex by remember(listState) {
            derivedStateOf {
                val info = listState.layoutInfo
                val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
                info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - center) }?.index
            }
        }

        // lastValue = the value this axis knows about. If `value` differs, it changed from
        // outside (a quick pick or the mouse wheel), so the axis rolls to it.
        val tracker = remember(listState) { AxisTracker(value) }

        LaunchedEffect(value, listState) {
            if (value == tracker.lastValue) return@LaunchedEffect
            tracker.lastValue = value
            val current = centerIndex ?: return@LaunchedEffect
            // Go the short way around: from 59 to 00 is one step forward.
            val distance = (value - current.mod(count) + count / 2).mod(count) - count / 2
            val (first, offset) = positionOf(current + distance)
            tracker.movingByCode = true
            try {
                listState.animateScrollToItem(first, offset)
            } finally {
                tracker.movingByCode = false
            }
        }

        // The user spun the axis: report each new number, with a tiny vibration.
        LaunchedEffect(listState) {
            snapshotFlow { centerIndex }.collect { index ->
                if (index != null && !tracker.movingByCode) {
                    val newValue = index.mod(count)
                    if (newValue != tracker.lastValue) {
                        tracker.lastValue = newValue
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onValueChange(newValue)
                    }
                }
            }
        }

        LazyRow(
            state = listState,
            // Snap = always stop exactly on a number, even after a strong flick.
            flingBehavior = rememberSnapFlingBehavior(listState, SnapPosition.Center),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(count * LOOPS) { index ->
                val itemValue = index.mod(count)
                val isSelected = index == centerIndex
                // On the tight minute axis, the numbers right beside the chosen one would touch it.
                val isCrowded = spacing < HOUR_SPACING && centerIndex?.let { abs(index - it) } == 1
                AxisMark(
                    text = when {
                        isSelected -> selectedLabel(itemValue)
                        isCrowded -> null
                        else -> label(itemValue)
                    },
                    isSelected = isSelected,
                    isAccent = isAccent(itemValue),
                    isTall = isTall(itemValue),
                    width = spacing,
                )
            }
        }

        // The marker: a dot that stays in the middle of the axis, halfway up the chosen line.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = LINE_BOTTOM + (TALL_LINE - DOT_SIZE) / 2)
                .size(DOT_SIZE)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
        )
    }
}

/** Plain notes for the axis. Changing them doesn't need to redraw the screen. */
private class AxisTracker(var lastValue: Int) {
    var movingByCode = false
}

/** One line on the axis, with its number if it has one. */
@Composable
private fun AxisMark(text: String?, isSelected: Boolean, isAccent: Boolean, isTall: Boolean, width: Dp) {
    val lineColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isAccent -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outline
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isAccent -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .padding(bottom = LINE_BOTTOM),
    ) {
        if (text != null) {
            Text(
                text = text,
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = textColor,
                // Wider than the line's space on purpose: the number may overlap its neighbors.
                modifier = Modifier
                    .wrapContentWidth(unbounded = true)
                    .padding(bottom = 4.dp),
            )
        }
        Box(
            modifier = Modifier
                .width(if (isSelected) 2.5.dp else 1.5.dp)
                .height(if (isTall || isSelected) TALL_LINE else 16.dp)
                .background(lineColor),
        )
    }
}
