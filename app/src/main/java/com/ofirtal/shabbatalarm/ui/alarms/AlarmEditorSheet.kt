package com.ofirtal.shabbatalarm.ui.alarms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ofirtal.shabbatalarm.R
import com.ofirtal.shabbatalarm.alarm.WEEK_ORDER
import com.ofirtal.shabbatalarm.alarm.ZmanShortcut
import com.ofirtal.shabbatalarm.ui.common.formatTime
import com.ofirtal.shabbatalarm.ui.common.is24HourClock
import com.ofirtal.shabbatalarm.zmanim.ZmanType
import java.time.DayOfWeek
import java.time.format.TextStyle

/**
 * The panel for adding or editing an alarm.
 *
 * @param shortcuts The zmanim quick picks, e.g. Sunrise.
 * @param onChange Called with "how to change the state", e.g. `{ it.withLabel("Shacharit") }`.
 * Passing the change, not a finished state, means fast scrolling never loses a step.
 * @param onSave Called with the final values when the user taps Save.
 * @param onDismiss Called on Cancel, Back, or tapping outside: nothing is saved.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditorSheet(
    state: AlarmEditorState,
    shortcuts: List<ZmanShortcut>,
    onChange: ((AlarmEditorState) -> AlarmEditorState) -> Unit,
    onSave: (AlarmEditorState) -> Unit,
    onDismiss: () -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding() // stay above the keyboard while typing a label
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            ) {
                Text(
                    text = stringResource(if (state.isNew) R.string.alarm_new else R.string.alarm_edit),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                ClockFormatSwitch(onUse24HourChange)
            }

            AxisTimePicker(state = state, onChange = onChange)

            if (shortcuts.isNotEmpty()) {
                SectionTitle(R.string.alarm_quick_pick)
                ZmanShortcutButtons(state, shortcuts, onChange)
            }

            SectionTitle(R.string.alarm_repeat)
            DayButtons(state, onChange)

            OutlinedTextField(
                value = state.label,
                onValueChange = { text -> onChange { it.withLabel(text) } },
                label = { Text(stringResource(R.string.alarm_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            )

            SectionTitle(R.string.alarm_extra_rings)
            ExtraRingsButtons(state, onChange)

            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel))
                }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { onSave(state) }) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }
}

/** 12h | 24h. The choice is saved and applies to the whole app. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClockFormatSwitch(onUse24HourChange: (Boolean) -> Unit) {
    val is24Hour = is24HourClock()
    SingleChoiceSegmentedButtonRow {
        SegmentedButton(
            selected = !is24Hour,
            onClick = { onUse24HourChange(false) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            icon = {}, // no check mark, to keep it small
        ) {
            Text(stringResource(R.string.alarm_format_12))
        }
        SegmentedButton(
            selected = is24Hour,
            onClick = { onUse24HourChange(true) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            icon = {},
        ) {
            Text(stringResource(R.string.alarm_format_24))
        }
    }
}

@Composable
private fun SectionTitle(titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
    )
}

/** Quick picks in two columns. Tapping one sets the alarm to that time. */
@Composable
private fun ZmanShortcutButtons(
    state: AlarmEditorState,
    shortcuts: List<ZmanShortcut>,
    onChange: ((AlarmEditorState) -> AlarmEditorState) -> Unit,
) {
    Column {
        shortcuts.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { shortcut ->
                    FilterChip(
                        selected = state.hour == shortcut.time.hour && state.minute == shortcut.time.minute,
                        onClick = { onChange { it.withTime(shortcut.time) } },
                        label = {
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Text(stringResource(shortcutName(shortcut)))
                                Text(formatTime(shortcut.time), style = MaterialTheme.typography.labelSmall)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                // A lone last item keeps half the width.
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

private fun shortcutName(shortcut: ZmanShortcut): Int = when (shortcut.type) {
    ZmanType.SUNRISE -> R.string.zman_sunrise_name
    ZmanType.SOF_ZMAN_SHMA -> R.string.zman_shma_name
    ZmanType.SOF_ZMAN_TFILA -> R.string.zman_tfila_name
    ZmanType.CANDLE_LIGHTING ->
        if (shortcut.day == DayOfWeek.FRIDAY) R.string.zman_candle_lighting_shabbat_name else R.string.zman_candle_lighting_holiday_name
    ZmanType.HAVDALAH ->
        if (shortcut.day == DayOfWeek.SATURDAY) R.string.zman_shabbat_ends_name else R.string.zman_holiday_ends_name
    else -> error("${shortcut.type} is not a quick pick")
}

/** S M T W T F S: tap to select or unselect. */
@Composable
private fun DayButtons(
    state: AlarmEditorState,
    onChange: ((AlarmEditorState) -> AlarmEditorState) -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        WEEK_ORDER.forEach { day ->
            // Screen readers say "Sunday", not just "S".
            val fullName = day.getDisplayName(TextStyle.FULL, locale)
            FilledIconToggleButton(
                checked = day in state.days,
                onCheckedChange = { onChange { it.withDayToggled(day) } },
                modifier = Modifier
                    .size(40.dp)
                    .semantics { contentDescription = fullName },
            ) {
                Text(day.getDisplayName(TextStyle.NARROW, locale))
            }
        }
    }
}

/** 0 1 2 3: how many more times the alarm rings by itself on Shabbat. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExtraRingsButtons(
    state: AlarmEditorState,
    onChange: ((AlarmEditorState) -> AlarmEditorState) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        for (count in 0..MAX_EXTRA_RINGS) {
            SegmentedButton(
                selected = state.extraRings == count,
                onClick = { onChange { it.withExtraRings(count) } },
                shape = SegmentedButtonDefaults.itemShape(index = count, count = MAX_EXTRA_RINGS + 1),
            ) {
                Text(count.toString())
            }
        }
    }
}
