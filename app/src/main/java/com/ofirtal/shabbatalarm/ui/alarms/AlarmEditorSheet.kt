package com.ofirtal.shabbatalarm.ui.alarms

import android.text.format.DateFormat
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ofirtal.shabbatalarm.R
import com.ofirtal.shabbatalarm.alarm.WEEK_ORDER
import java.time.format.TextStyle

/**
 * The panel for adding or editing an alarm.
 *
 * @param onChange Called whenever the user changes the days, label or extra rings.
 * @param onSave Called with the final values when the user taps Save.
 * @param onDismiss Called on Cancel, Back, or tapping outside: nothing is saved.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditorSheet(
    state: AlarmEditorState,
    onChange: (AlarmEditorState) -> Unit,
    onSave: (AlarmEditorState) -> Unit,
    onDismiss: () -> Unit,
) {
    // The clock dial keeps its own hour and minute. We read them when Save is tapped.
    val timePickerState = rememberTimePickerState(
        initialHour = state.hour,
        initialMinute = state.minute,
        is24Hour = DateFormat.is24HourFormat(LocalContext.current),
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // Open fully, because the clock dial needs the room.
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
            Text(
                text = stringResource(if (state.isNew) R.string.alarm_new else R.string.alarm_edit),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            TimePicker(
                state = timePickerState,
                layoutType = TimePickerLayoutType.Vertical,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )

            SectionTitle(R.string.alarm_repeat)
            DayButtons(state, onChange)

            OutlinedTextField(
                value = state.label,
                onValueChange = { onChange(state.withLabel(it)) },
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
                Button(
                    onClick = {
                        onSave(state.copy(hour = timePickerState.hour, minute = timePickerState.minute))
                    },
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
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

/** S M T W T F S: tap to select or unselect. */
@Composable
private fun DayButtons(state: AlarmEditorState, onChange: (AlarmEditorState) -> Unit) {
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
                onCheckedChange = { onChange(state.withDayToggled(day)) },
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
private fun ExtraRingsButtons(state: AlarmEditorState, onChange: (AlarmEditorState) -> Unit) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        for (count in 0..MAX_EXTRA_RINGS) {
            SegmentedButton(
                selected = state.extraRings == count,
                onClick = { onChange(state.withExtraRings(count)) },
                shape = SegmentedButtonDefaults.itemShape(index = count, count = MAX_EXTRA_RINGS + 1),
            ) {
                Text(count.toString())
            }
        }
    }
}
