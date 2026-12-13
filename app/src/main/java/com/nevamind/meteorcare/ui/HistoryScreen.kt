package com.nevamind.meteorcare.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nevamind.meteorcare.data.AppData
import com.nevamind.meteorcare.ui.theme.tileColors
import java.time.LocalDate

private sealed interface Entry {
    val epochDay: Long
    val km: Int
    data class Service(val id: String, override val epochDay: Long, override val km: Int, val note: String) : Entry
    data class Reading(val id: String, override val epochDay: Long, override val km: Int) : Entry
}

@Composable
fun HistoryScreen(
    data: AppData,
    onDeleteReading: (String) -> Unit,
    onDeleteService: (String) -> Unit,
) {
    val baseline = data.odometerBaselineKm
    val entries: List<Entry> = buildList {
        data.services.forEach { add(Entry.Service(it.id, it.epochDay, it.km, it.note)) }
        data.readings.forEach { add(Entry.Reading(it.id, it.epochDay, it.km)) }
    }.sortedWith(compareByDescending<Entry> { it.epochDay }.thenByDescending { it.km })

    val tiles = tileColors()

    if (entries.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Nothing logged yet.\nUpdate your km or log a service from Home.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(entries, key = { it.key() }) { entry ->
            val isService = entry is Entry.Service
            Tile(background = if (isService) tiles.a else MaterialTheme.colorScheme.surface) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (isService) Icons.Filled.Build else Icons.Filled.Speed,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (isService) "Service" else "Odometer reading",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "${(baseline + entry.km).km()}  ·  ${LocalDate.ofEpochDay(entry.epochDay).pretty()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (entry is Entry.Service && entry.note.isNotBlank()) {
                            Text(
                                entry.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = {
                        when (entry) {
                            is Entry.Service -> onDeleteService(entry.id)
                            is Entry.Reading -> onDeleteReading(entry.id)
                        }
                    }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

private fun Entry.key(): String = when (this) {
    is Entry.Service -> "s_$id"
    is Entry.Reading -> "r_$id"
}
