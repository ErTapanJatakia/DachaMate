package com.dachamate.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dachamate.app.data.DachaPropertyRecord
import com.dachamate.app.data.PropertyInspection
import com.dachamate.app.data.SoilAmendment
import com.dachamate.app.data.SoilProfile
import com.dachamate.app.ui.theme.LocalDachaMateColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter

internal const val ENHANCEMENT_FOREST_ARGB: Long = 0xFF315C45
internal const val ENHANCEMENT_MUTED_ARGB: Long = 0xFF66736B

@Composable
fun SoilAmendmentHistoryCard(profile: SoilProfile, entries: List<SoilAmendment>, onAdd: () -> Unit) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val english = locale.language == "en"
    val semantic = LocalDachaMateColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (semantic.isDark) 0.35f else 0.18f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (english) "Amendment history" else "История внесения добавок",
                modifier = Modifier.semantics { heading() },
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            if (entries.isEmpty()) {
                Text(
                    if (english) "No amendments recorded for this soil profile." else "Для этого профиля добавки ещё не записаны.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            entries.forEach { entry ->
                val date = runCatching { LocalDate.ofEpochDay(entry.appliedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrDefault("")
                val quantity = entry.quantity?.let { " · $it ${entry.unit}" }.orEmpty()
                Text("$date · ${entry.material}$quantity", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
                if (entry.notes.isNotBlank()) {
                    Text(entry.notes, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(14.dp),
            ) { Text(if (english) "Record soil amendment" else "Записать добавку") }
        }
    }
}

@Composable
fun AddSoilAmendmentDialog(profile: SoilProfile, onDismiss: () -> Unit, onSave: (String, Double?, String, String) -> Unit) {
    val english = LocalContext.current.resources.configuration.locales[0].language == "en"
    var material by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = { Text(if (english) "Record soil amendment" else "Записать добавку в почву", modifier = Modifier.semantics { heading() }) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(profile.zoneName.ifBlank { if (english) "General zone" else "Общая зона" }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(material, { material = it.take(80) }, label = { Text(if (english) "Material (compost, manure, lime…)" else "Материал (компост, навоз, известь…)") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(quantity, { quantity = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) }, label = { Text(if (english) "Quantity (optional)" else "Количество (необязательно)") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(unit, { unit = it.take(20) }, label = { Text(if (english) "Unit" else "Единица") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notes, { notes = it.take(500) }, label = { Text(if (english) "Notes" else "Примечания") }, minLines = 2, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(material.trim(), quantity.toDoubleOrNull(), unit.trim(), notes.trim()) },
                enabled = material.isNotBlank(),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) { Text(if (english) "Save" else "Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(if (english) "Cancel" else "Отмена")
            }
        },
    )
}

@Composable
fun PropertyInspectionHistoryCard(
    record: DachaPropertyRecord,
    entries: List<PropertyInspection>,
    onAdd: () -> Unit,
    onRemove: (PropertyInspection) -> Unit = {},
) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val english = locale.language == "en"
    val semantic = LocalDachaMateColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (semantic.isDark) 0.35f else 0.18f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (english) "Inspection history" else "История осмотров",
                modifier = Modifier.semantics { heading() },
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            if (entries.isEmpty()) {
                Text(
                    if (english) "No inspections recorded for this property." else "Для этого объекта осмотры ещё не записаны.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            entries.forEach { entry ->
                val date = runCatching { LocalDate.ofEpochDay(entry.inspectedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrDefault("")
                Text("$date · ${entry.condition}", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                if (entry.defects.isNotBlank()) Text((if (english) "Defects: " else "Дефекты: ") + entry.defects, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                if (entry.recommendedAction.isNotBlank()) Text((if (english) "Action: " else "Действие: ") + entry.recommendedAction, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                if (entry.followUpTaskId.isNotBlank()) Text(if (english) "Follow-up task created" else "Создана задача для последующего обслуживания", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                entry.nextReviewEpochDay?.let { reviewDay ->
                    val reviewDate = runCatching { LocalDate.ofEpochDay(reviewDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrDefault("")
                    val overdue = reviewDay <= LocalDate.now().toEpochDay()
                    Text(
                        (if (english) "Next inspection: " else "Следующий осмотр: ") + reviewDate +
                            if (overdue) (if (english) " · Due" else " · Срок наступил") else "",
                        color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                TextButton(
                    onClick = { onRemove(entry) },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(if (english) "Delete inspection" else "Удалить осмотр", color = MaterialTheme.colorScheme.error)
                }
            }
            Button(
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(14.dp),
            ) { Text(if (english) "Record inspection" else "Записать осмотр") }
        }
    }
}

@Composable
fun AddPropertyInspectionDialog(record: DachaPropertyRecord, onDismiss: () -> Unit, onSave: (String, String, String, Long?) -> Unit) {
    val english = LocalContext.current.resources.configuration.locales[0].language == "en"
    var condition by rememberSaveable { mutableStateOf("GOOD") }
    var defects by rememberSaveable { mutableStateOf("") }
    var action by rememberSaveable { mutableStateOf("") }
    var nextReviewDate by rememberSaveable { mutableStateOf("") }
    val parsedReviewDay: Long? = remember(nextReviewDate) {
        if (nextReviewDate.isBlank()) null
        else runCatching { LocalDate.parse(nextReviewDate.trim()).toEpochDay() }.getOrNull()
    }
    val reviewDateValid = nextReviewDate.isBlank() || parsedReviewDay != null
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = { Text(if (english) "Inspect property" else "Осмотр объекта", modifier = Modifier.semantics { heading() }) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(record.name, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Text(
                    if (english) "Condition: EXCELLENT, GOOD, FAIR, POOR or CRITICAL" else "Состояние: EXCELLENT, GOOD, FAIR, POOR или CRITICAL",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(condition, { condition = it.uppercase().take(20) }, label = { Text(if (english) "Condition" else "Состояние") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(defects, { defects = it.take(700) }, label = { Text(if (english) "Defects / observations" else "Дефекты / наблюдения") }, minLines = 2, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(action, { action = it.take(700) }, label = { Text(if (english) "Recommended maintenance action" else "Рекомендуемое обслуживание") }, minLines = 2, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    nextReviewDate,
                    { nextReviewDate = it.take(10) },
                    label = { Text(if (english) "Next inspection date (YYYY-MM-DD, optional)" else "Дата следующего осмотра (ГГГГ-ММ-ДД, необязательно)") },
                    supportingText = {
                        if (!reviewDateValid) Text(if (english) "Enter a valid calendar date." else "Введите корректную календарную дату.")
                    },
                    isError = !reviewDateValid,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(condition, defects.trim(), action.trim(), parsedReviewDay) },
                enabled = reviewDateValid,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) { Text(if (english) "Save inspection" else "Сохранить осмотр") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text(if (english) "Cancel" else "Отмена")
            }
        },
    )
}
