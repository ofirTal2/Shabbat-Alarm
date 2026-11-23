package com.ofirtal.shabbatalarm.ui.alarms

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ofirtal.shabbatalarm.R
import com.ofirtal.shabbatalarm.alarm.DaysDescription
import com.ofirtal.shabbatalarm.alarm.describeDays
import com.ofirtal.shabbatalarm.data.alarm.Alarm
import com.ofirtal.shabbatalarm.ui.common.SwipeToRemove
import com.ofirtal.shabbatalarm.ui.common.formatTime
import com.ofirtal.shabbatalarm.ui.common.showWithUndo
import com.ofirtal.shabbatalarm.ui.theme.ShabbatAlarmTheme
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.format.TextStyle

/** The Alarms tab. Gets its data from [AlarmsViewModel] and passes it to [AlarmsContent]. */
@Composable
fun AlarmsScreen(
    modifier: Modifier = Modifier,
    viewModel: AlarmsViewModel = viewModel(factory = AlarmsViewModel.Factory),
) {
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val editor by viewModel.editor.collectAsStateWithLifecycle()
    val zmanShortcuts by viewModel.zmanShortcuts.collectAsStateWithLifecycle()

    // The add/edit panel: shown only while there's something to edit.
    editor?.let { state ->
        AlarmEditorSheet(
            state = state,
            shortcuts = zmanShortcuts,
            onChange = viewModel::updateEditor,
            onSave = viewModel::saveEditor,
            onDismiss = viewModel::closeEditor,
            onUse24HourChange = viewModel::setUse24Hour,
        )
    }

    // null for a moment while the database loads; show nothing until then.
    alarms?.let { list ->
        AlarmsContent(
            alarms = list,
            onAdd = viewModel::startNewAlarm,
            onEdit = viewModel::startEditing,
            onEnabledChange = viewModel::setEnabled,
            onDelete = viewModel::delete,
            onRestore = viewModel::restore,
            modifier = modifier,
        )
    }
}

/** Draws the list from ready data. No ViewModel, so it works in a @Preview. */
@Composable
fun AlarmsContent(
    alarms: List<Alarm>,
    onAdd: () -> Unit,
    onEdit: (Alarm) -> Unit,
    onEnabledChange: (Alarm, Boolean) -> Unit,
    onDelete: (Alarm) -> Unit,
    onRestore: (Alarm) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deletedMessage = stringResource(R.string.alarm_deleted)
    val undoLabel = stringResource(R.string.action_undo)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // Space at the bottom so the + button never covers the last alarm.
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.alarms_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(16.dp),
                )
            }
            if (alarms.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.alarms_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
            items(alarms, key = { it.id }) { alarm ->
                SwipeToRemove(
                    onRemove = {
                        onDelete(alarm)
                        scope.launch {
                            snackbarHostState.showWithUndo(deletedMessage, undoLabel) {
                                onRestore(alarm)
                            }
                        }
                    },
                    modifier = Modifier.animateItem(),
                ) {
                    AlarmRow(
                        alarm = alarm,
                        onClick = { onEdit(alarm) },
                        onEnabledChange = { enabled -> onEnabledChange(alarm, enabled) },
                    )
                }
                HorizontalDivider()
            }
        }

        FloatingActionButton(
            onClick = onAdd,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = stringResource(R.string.alarm_add),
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

@Composable
private fun AlarmRow(alarm: Alarm, onClick: () -> Unit, onEnabledChange: (Boolean) -> Unit) {
    val time = formatTime(alarm.time)
    val switchDescription = stringResource(R.string.alarm_switch_description, time)
    // Alarms that are off look faded.
    val textColor = if (alarm.enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = stringResource(R.string.alarm_edit), onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = time, style = MaterialTheme.typography.headlineMedium, color = textColor)
            Text(
                text = alarmDetails(alarm),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = alarm.enabled,
            onCheckedChange = onEnabledChange,
            modifier = Modifier.semantics { contentDescription = switchDescription },
        )
    }
}

/** e.g. "Sun–Thu · Shacharit", or just "Once" when there's no label. */
@Composable
private fun alarmDetails(alarm: Alarm): String {
    val days = daysText(alarm.days)
    return if (alarm.label.isBlank()) {
        days
    } else {
        stringResource(R.string.alarm_days_and_label, days, alarm.label)
    }
}

@Composable
private fun daysText(days: Set<DayOfWeek>): String {
    val locale = LocalConfiguration.current.locales[0]
    fun shortName(day: DayOfWeek) = day.getDisplayName(TextStyle.SHORT, locale)

    return when (val description = describeDays(days)) {
        DaysDescription.Once -> stringResource(R.string.alarm_once)
        DaysDescription.EveryDay -> stringResource(R.string.alarm_every_day)
        is DaysDescription.Range -> stringResource(
            R.string.alarm_days_range,
            shortName(description.first),
            shortName(description.last),
        )
        is DaysDescription.Days -> description.days.joinToString(
            separator = stringResource(R.string.alarm_days_separator),
            transform = ::shortName,
        )
    }
}

@Preview(showBackground = true, heightDp = 500)
@Composable
private fun AlarmsContentPreview() {
    ShabbatAlarmTheme {
        AlarmsContent(
            alarms = listOf(
                Alarm(
                    id = 1,
                    hour = 6,
                    minute = 30,
                    days = setOf(
                        DayOfWeek.SUNDAY,
                        DayOfWeek.MONDAY,
                        DayOfWeek.TUESDAY,
                        DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY,
                    ),
                    label = "Shacharit",
                ),
                Alarm(id = 2, hour = 8, minute = 0, days = setOf(DayOfWeek.SATURDAY), enabled = false),
                Alarm(id = 3, hour = 14, minute = 0),
            ),
            onAdd = {},
            onEdit = {},
            onEnabledChange = { _, _ -> },
            onDelete = {},
            onRestore = {},
        )
    }
}

@Preview(name = "Empty", showBackground = true, heightDp = 300)
@Composable
private fun AlarmsContentEmptyPreview() {
    ShabbatAlarmTheme {
        AlarmsContent(
            alarms = emptyList(),
            onAdd = {},
            onEdit = {},
            onEnabledChange = { _, _ -> },
            onDelete = {},
            onRestore = {},
        )
    }
}
