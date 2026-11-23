package com.ofirtal.shabbatalarm.ui.alarms

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import androidx.core.net.toUri
import com.ofirtal.shabbatalarm.R
import com.ofirtal.shabbatalarm.alarm.WEEK_ORDER
import com.ofirtal.shabbatalarm.alarm.ZmanShortcut
import com.ofirtal.shabbatalarm.ui.common.is24HourClock
import com.ofirtal.shabbatalarm.zmanim.ZmanType
import java.time.DayOfWeek
import java.time.format.TextStyle

/** Which small pop-up is open in the panel. */
private enum class EditorDialog { LABEL, RING_LENGTH, SNOOZE }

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
    val context = LocalContext.current
    var openDialog by rememberSaveable { mutableStateOf<EditorDialog?>(null) }

    // Opens Android's own list of alarm sounds, and receives the user's choice.
    val soundPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val picked = IntentCompat.getParcelableExtra(
                result.data!!,
                RingtoneManager.EXTRA_RINGTONE_PICKED_URI,
                Uri::class.java,
            )
            val default = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            // The default sound is saved as null, so it follows the phone if that changes.
            onChange { it.copy(soundUri = picked?.takeIf { uri -> uri != default }?.toString()) }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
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
                ZmanShortcutRow(state, shortcuts, onChange)
            }

            DayButtons(state, onChange)

            Spacer(Modifier.size(8.dp))
            SettingRow(
                title = stringResource(R.string.alarm_label),
                value = state.label.ifBlank { stringResource(R.string.alarm_none) },
                onClick = { openDialog = EditorDialog.LABEL },
            )
            SettingRow(
                title = stringResource(R.string.alarm_sound),
                value = soundName(context, state.soundUri),
                onClick = { soundPicker.launch(soundPickerIntent(state.soundUri)) },
            )
            SettingRow(
                title = stringResource(R.string.alarm_ring_length),
                value = ringLengthText(state.ringSeconds),
                onClick = { openDialog = EditorDialog.RING_LENGTH },
            )
            SettingRow(
                title = stringResource(R.string.alarm_snooze),
                value = snoozeText(state.extraRings),
                onClick = { openDialog = EditorDialog.SNOOZE },
            )

            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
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

    when (openDialog) {
        EditorDialog.LABEL -> LabelDialog(
            label = state.label,
            onSave = { text ->
                onChange { it.withLabel(text) }
                openDialog = null
            },
            onDismiss = { openDialog = null },
        )
        EditorDialog.RING_LENGTH -> ChoiceDialog(
            title = stringResource(R.string.alarm_ring_length),
            options = RING_LENGTH_OPTIONS,
            selected = state.ringSeconds,
            optionText = { ringLengthText(it) },
            onSelect = { seconds ->
                onChange { it.copy(ringSeconds = seconds) }
                openDialog = null
            },
            onDismiss = { openDialog = null },
        )
        EditorDialog.SNOOZE -> ChoiceDialog(
            title = stringResource(R.string.alarm_snooze),
            options = (0..MAX_EXTRA_RINGS).toList(),
            selected = state.extraRings,
            optionText = { snoozeText(it) },
            onSelect = { count ->
                onChange { it.withExtraRings(count) }
                openDialog = null
            },
            onDismiss = { openDialog = null },
        )
        null -> Unit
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

/** One line: a name, its current value, and an arrow. Tap to change it. */
@Composable
private fun SettingRow(title: String, value: String, onClick: () -> Unit) {
    // The arrow points toward the end of the line: right in English, left in Hebrew.
    val arrowRotation = if (LocalLayoutDirection.current == LayoutDirection.Ltr) -90f else 90f

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 180.dp),
        )
        Icon(
            painter = painterResource(R.drawable.ic_expand_more),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rotate(arrowRotation),
        )
    }
}

/** A small pop-up with a list of choices. Tapping one picks it and closes. */
@Composable
private fun <T> ChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    optionText: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = option == selected,
                                onClick = { onSelect(option) },
                                role = Role.RadioButton,
                            )
                            .padding(vertical = 10.dp),
                    ) {
                        RadioButton(selected = option == selected, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(optionText(option))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun LabelDialog(label: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf(label) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() } // opens the keyboard right away

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.alarm_label)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(MAX_LABEL_LENGTH) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focus),
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

/** e.g. 30 → "30 sec", 120 → "2 min". */
@Composable
private fun ringLengthText(seconds: Int): String =
    if (seconds < 60) {
        stringResource(R.string.alarm_seconds_value, seconds)
    } else {
        stringResource(R.string.alarm_minutes_value, seconds / 60)
    }

/** e.g. 0 → "Off", 1 → "1 time", 2 → "2 times". */
@Composable
private fun snoozeText(count: Int): String =
    if (count == 0) {
        stringResource(R.string.alarm_off)
    } else {
        pluralStringResource(R.plurals.alarm_times, count, count)
    }

/** The sound's name, or "Default". A deleted sound also falls back to "Default". */
@Composable
private fun soundName(context: Context, soundUri: String?): String {
    val defaultName = stringResource(R.string.alarm_sound_default)
    return remember(soundUri, defaultName) {
        soundUri?.let { uri ->
            runCatching { RingtoneManager.getRingtone(context, uri.toUri())?.getTitle(context) }.getOrNull()
        } ?: defaultName
    }
}

/** The request that opens Android's alarm sound list, with the current sound marked. */
private fun soundPickerIntent(soundUri: String?): Intent {
    val default = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
    return Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false) // an alarm must make a sound
        putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, default)
        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, soundUri?.toUri() ?: default)
    }
}

/** Quick picks in one line that swipes sideways. Tapping one sets the alarm to that time. */
@Composable
private fun ZmanShortcutRow(
    state: AlarmEditorState,
    shortcuts: List<ZmanShortcut>,
    onChange: ((AlarmEditorState) -> AlarmEditorState) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
    ) {
        shortcuts.forEach { shortcut ->
            FilterChip(
                selected = state.hour == shortcut.time.hour && state.minute == shortcut.time.minute,
                onClick = { onChange { it.withTime(shortcut.time) } },
                label = { Text(stringResource(shortcutName(shortcut))) },
            )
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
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
