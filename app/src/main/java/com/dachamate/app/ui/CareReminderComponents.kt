package com.dachamate.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dachamate.app.R
import com.dachamate.app.data.GardenCareReminder
import java.time.LocalDate

private val CareForest = androidx.compose.ui.graphics.Color(0xFF1E513B)
private val CareMuted = androidx.compose.ui.graphics.Color(0xFF626F66)

@Composable
fun CareReminderRow(reminder: GardenCareReminder, onDelete: () -> Unit) {
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(reminder.title, fontWeight = FontWeight.SemiBold, color = CareForest)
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
        Text(details.joinToString(" · "), color = CareMuted)
        if (reminder.note.isNotBlank()) Text(reminder.note, color = CareMuted)
        TextButton(onClick = onDelete) { Text(stringResource(R.string.care_delete_reminder)) }
    }
}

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
        title = { Text(stringResource(R.string.care_add_reminder)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it.take(80) }, label = { Text(stringResource(R.string.care_reminder_title)) }, singleLine = true)
                OutlinedTextField(plantName, { plantName = it.take(80) }, label = { Text(stringResource(R.string.care_plant_optional)) }, singleLine = true)
                Text(stringResource(R.string.care_reminder_type), fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    typeOptions.forEach { (key, label) ->
                        TextButton(
                            modifier = Modifier.semantics {
                                role = Role.RadioButton
                                selected = type == key
                            },
                            onClick = { type = key },
                        ) {
                            Text(if (type == key) "✓ $label" else label, color = if (type == key) CareForest else CareMuted)
                        }
                    }
                }
                OutlinedTextField(dueDate, { dueDate = it.take(10) }, label = { Text(stringResource(R.string.care_due_date)) }, singleLine = true)
                OutlinedTextField(repeatDays, { repeatDays = it.filter(Char::isDigit).take(3) }, label = { Text(stringResource(R.string.care_repeat_interval)) }, singleLine = true)
                OutlinedTextField(note, { note = it.take(500) }, label = { Text(stringResource(R.string.care_note_optional)) }, minLines = 2)
                Text(stringResource(R.string.care_repeat_hint), color = CareMuted)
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
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}


@Composable
fun NotificationPreferenceRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().toggleable(
            value = checked,
            role = Role.Checkbox,
            onValueChange = onCheckedChange,
        ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), color = CareMuted)
        androidx.compose.material3.Checkbox(
            checked = checked,
            onCheckedChange = null,
        )
    }
}
