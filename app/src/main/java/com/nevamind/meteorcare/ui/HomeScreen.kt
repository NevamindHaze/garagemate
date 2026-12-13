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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nevamind.meteorcare.data.AppData
import com.nevamind.meteorcare.logic.ServiceSchedule
import com.nevamind.meteorcare.logic.Severity
import com.nevamind.meteorcare.ui.theme.statusColors
import com.nevamind.meteorcare.ui.theme.tileColors
import java.time.LocalDate

@Composable
fun HomeScreen(
    data: AppData,
    onLogKm: () -> Unit,
    onLogService: () -> Unit,
) {
    val status = ServiceSchedule.status(data, LocalDate.now())
    val dashKm = ServiceSchedule.latestRawKm(data)      // what the bike's odometer shows
    val baseline = data.odometerBaselineKm
    val tiles = tileColors()
    val sc = statusColors()
    val statusColor = when (status.severity) {
        Severity.OK -> sc.ok
        Severity.SOON -> sc.soon
        Severity.OVERDUE -> sc.overdue
    }
    val statusIcon: ImageVector = when (status.severity) {
        Severity.OK -> Icons.Filled.CheckCircle
        Severity.SOON -> Icons.Filled.WarningAmber
        Severity.OVERDUE -> Icons.Filled.ErrorOutline
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            "Royal Enfield Meteor 350",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Current odometer
        Tile(background = tiles.d) {
            Text("Current odometer", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                dashKm.km(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.SemiBold,
            )
            if (baseline > 0) {
                Spacer(Modifier.height(6.dp))
                StatLine("Lifetime total", status.currentKm.km())
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = onLogKm, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Update km")
            }
        }

        // Next service — countdown + progress
        Tile(background = tiles.b) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(10.dp))
                Text("Next service", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(14.dp))

            val kmOver = status.kmRemaining < 0
            val days = status.daysRemaining
            val daysOver = days != null && days < 0
            Row(modifier = Modifier.fillMaxWidth()) {
                CountItem(
                    value = "%,d".format(if (kmOver) -status.kmRemaining else status.kmRemaining),
                    label = if (kmOver) "km over" else "km to go",
                    color = statusColor,
                )
                CountItem(
                    value = when {
                        days == null -> "—"
                        daysOver -> "${-days}"
                        else -> "$days"
                    },
                    label = when {
                        days == null -> "days"
                        daysOver -> "days over"
                        else -> "days to go"
                    },
                    color = statusColor,
                )
            }

            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { status.progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = statusColor,
                trackColor = statusColor.copy(alpha = 0.18f),
                gapSize = 0.dp,
                drawStopIndicator = {},
            )

            Spacer(Modifier.height(14.dp))
            StatLine("Due at", (status.dueKm - baseline).km())
            status.dueDate?.let { StatLine("Due by", it.pretty()) }
        }

        // Last service
        Tile(background = tiles.a) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text("Last service", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(10.dp))
            val last = status.lastService
            if (last == null) {
                Text(
                    "No service logged yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                StatLine("Odometer", last.km.km())
                StatLine("Date", LocalDate.ofEpochDay(last.epochDay).pretty())
                if (last.note.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        last.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onLogService, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Log a service")
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun RowScope.CountItem(value: String, label: String, color: Color) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            value,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = color,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
