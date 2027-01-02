package com.dachamate.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dachamate.app.R
import com.dachamate.app.data.GardenCareReminder
import com.dachamate.app.ui.theme.LocalDachaMateColors
import java.time.LocalDate

@Composable
fun CareReminderRow(reminder: GardenCareReminder, onDelete: () -> Unit) {
    val semantic = LocalDachaMateColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (semantic.isDark) 0.35f else 0.16f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                reminder.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            val typeLabel = when (reminder.type) {
                "FERTILIZE" -> stringResource(R.string.care_type_fertilize)
                "PRUNE" -> stringResource(R.string.care_type_prune)
                "PEST_CHECK" -> stringResource(R.string.care_type_pest)
                "HARVEST_CHECK" -> stringResource(R.string.care_type_harvest)
                else -> stringResource(R.string.care_type_custom)
            }
            val details = listOf(
                typeLabel,
                reminder.plantName,
                runCatching { LocalDate.ofEpochDay(reminder.dueEpochDay).toString() }.getOrDefault(reminder.dueEpochDay.toString()),
                if (reminder.repeatIntervalDays > 0) stringResource(R.string.care_repeat_days, reminder.repeatIntervalDays) else stringResource(R.string.care_one_time),
            ).filter { it.isNotBlank() }
            Text(details.joinToString(" · "), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            if (reminder.note.isNotBlank()) {
                Text(reminder.note, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onDelete, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(stringResource(R.string.care_delete_reminder), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CareReminderDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long, Int, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var plantName by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("FERTILIZE") }
    var dueDate by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var repeatDays by remember { mutableStateOf("0") }
    var note by remember { mutableStateOf("") }
    val parsedDate = runCatching { LocalDate.parse(dueDate) }.getOrNull()
    val parsedRepeat = repeatDays.toIntOrNull()?.coerceIn(0, 365)
    val typeOptions = listOf(
        "FERTILIZE" to stringResource(R.string.care_type_fertilize),
        "PRUNE" to stringResource(R.string.care_type_prune),
        "PEST_CHECK" to stringResource(R.string.care_type_pest),
        "HARVEST_CHECK" to stringResource(R.string.care_type_harvest),
        "CUSTOM" to stringResource(R.string.care_type_custom),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = { Text(stringResource(R.string.care_add_reminder), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .testTag("care_reminder_dialog_content"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    title,
                    { title = it.take(80) },
                    label = { Text(stringResource(R.string.care_reminder_title)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    plantName,
                    { plantName = it.take(80) },
                    label = { Text(stringResource(R.string.care_plant_optional)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    stringResource(R.string.care_reminder_type),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    typeOptions.forEach { (key, label) ->
                        val isSelected = type == key
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = { type = key },
                                )
                                .testTag("care_reminder_type_$key"),
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(text = label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    dueDate,
                    { dueDate = it.take(10) },
                    label = { Text(stringResource(R.string.care_due_date)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    repeatDays,
                    { repeatDays = it.filter(Char::isDigit).take(3) },
                    label = { Text(stringResource(R.string.care_repeat_interval)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    note,
                    { note = it.take(500) },
                    label = { Text(stringResource(R.string.care_note_optional)) },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    stringResource(R.string.care_repeat_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && parsedDate != null && parsedRepeat != null) {
                        onSave(title.trim(), plantName.trim(), type, parsedDate.toEpochDay(), parsedRepeat, note.trim())
                    }
                },
                enabled = title.isNotBlank() && parsedDate != null && parsedRepeat != null,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
fun NotificationPreferenceRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                // Keep one explicit focus target for the whole preference row. The
                // toggleable modifier's implicit focus node was not consistently
                // accepting RequestFocus in the emulator accessibility runtime.
                .focusable()
                .pointerInput(checked) {
                    detectTapGestures(onTap = { onCheckedChange(!checked) })
                }
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyUp &&
                        (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                    ) {
                        onCheckedChange(!checked)
                        true
                    } else false
                }
                .semantics(mergeDescendants = true) {
                    role = Role.Checkbox
                    toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                    onClick(label = null) {
                        onCheckedChange(!checked)
                        true
                    }
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                modifier = Modifier.clearAndSetSemantics { },
            )
        }
    }
}
