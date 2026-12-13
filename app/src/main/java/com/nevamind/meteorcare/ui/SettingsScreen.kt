package com.nevamind.meteorcare.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nevamind.meteorcare.data.AppData
import com.nevamind.meteorcare.data.Schedule
import java.time.LocalDate

private const val MILLIS_PER_DAY = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    data: AppData,
    onSetPurchaseDate: (LocalDate?) -> Unit,
    onSetSchedule: (Schedule) -> Unit,
    onSetBaseline: (Int) -> Unit,
) {
    val s = data.schedule
    var firstKm by remember(s) { mutableStateOf(s.firstServiceKm.toString()) }
    var stepKm by remember(s) { mutableStateOf(s.stepKm.toString()) }
    var firstDays by remember(s) { mutableStateOf(s.firstServiceDays.toString()) }
    var months by remember(s) { mutableStateOf(s.intervalMonths.toString()) }
    var baseline by remember(data.odometerBaselineKm) { mutableStateOf(data.odometerBaselineKm.toString()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val purchase = data.purchaseEpochDay?.let { LocalDate.ofEpochDay(it) }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = (purchase ?: LocalDate.now()).toEpochDay() * MILLIS_PER_DAY,
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { onSetPurchaseDate(LocalDate.ofEpochDay(it / MILLIS_PER_DAY)) }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) { DatePicker(state = pickerState) }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Tile {
            Text("Bike", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            StatLine("Purchase date", purchase?.pretty() ?: "Not set")
            Spacer(Modifier.height(10.dp))
            Row {
                OutlinedButton(onClick = { showDatePicker = true }) { Text("Set date") }
                if (purchase != null) {
                    Spacer(Modifier.width(10.dp))
                    TextButton(onClick = { onSetPurchaseDate(null) }) { Text("Clear") }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Used to time the first service when no service is logged yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Tile {
            Text("Odometer reset", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "If your odometer was replaced or reset, enter the lifetime km ridden BEFORE the reset. " +
                    "GarageMate adds it to your dash readings, so services keep counting on true lifetime km. " +
                    "Leave 0 if your odometer has never been reset.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            NumberField("Km before reset (baseline)", baseline) { baseline = it }
            Spacer(Modifier.height(10.dp))
            StatLine("Current lifetime", com.nevamind.meteorcare.logic.ServiceSchedule.currentKm(data).km())
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSetBaseline(baseline.toIntOrNull() ?: 0) },
            ) { Text("Save baseline") }
        }

        Tile {
            Text("Service schedule", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Royal Enfield Meteor 350 defaults. The recurring interval counts from your last " +
                    "logged service. Edit to match your own owner's manual.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            NumberField("First service (km)", firstKm) { firstKm = it }
            Spacer(Modifier.height(10.dp))
            NumberField("First service (days)", firstDays) { firstDays = it }
            Spacer(Modifier.height(10.dp))
            NumberField("Then every (km)", stepKm) { stepKm = it }
            Spacer(Modifier.height(10.dp))
            NumberField("Then every (months)", months) { months = it }
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onSetSchedule(
                        Schedule(
                            firstServiceKm = firstKm.toIntOrNull()?.coerceAtLeast(1) ?: s.firstServiceKm,
                            stepKm = stepKm.toIntOrNull()?.coerceAtLeast(1) ?: s.stepKm,
                            firstServiceDays = firstDays.toIntOrNull()?.coerceAtLeast(1) ?: s.firstServiceDays,
                            intervalMonths = months.toIntOrNull()?.coerceAtLeast(1) ?: s.intervalMonths,
                        )
                    )
                },
            ) { Text("Save schedule") }
        }

        Tile {
            Text("About", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "GarageMate keeps every reading and service on your phone only — no account, no servers.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter { c -> c.isDigit() }) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
}
