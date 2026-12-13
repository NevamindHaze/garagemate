package com.nevamind.meteorcare.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.nevamind.meteorcare.MainViewModel
import androidx.compose.runtime.collectAsState

private enum class Tab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Filled.Home),
    HISTORY("History", Icons.AutoMirrored.Filled.List),
    SETTINGS("Settings", Icons.Filled.Settings),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(vm: MainViewModel) {
    val data by vm.data.collectAsState()
    var tab by remember { mutableStateOf(Tab.HOME) }
    var dialog by remember { mutableStateOf<DialogKind?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("GarageMate") }) },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
                    )
                }
            }
        },
    ) { inner ->
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize().padding(inner)) {
            when (tab) {
                Tab.HOME -> HomeScreen(
                    data = data,
                    onLogKm = { dialog = DialogKind.KM },
                    onLogService = { dialog = DialogKind.SERVICE },
                )
                Tab.HISTORY -> HistoryScreen(
                    data = data,
                    onDeleteReading = vm::deleteReading,
                    onDeleteService = vm::deleteService,
                )
                Tab.SETTINGS -> SettingsScreen(
                    data = data,
                    onSetPurchaseDate = vm::setPurchaseDate,
                    onSetSchedule = vm::setSchedule,
                    onSetBaseline = vm::setBaseline,
                )
            }
        }
    }

    when (dialog) {
        DialogKind.KM -> LogDialog(
            title = "Update odometer",
            confirmLabel = "Save",
            showNote = false,
            initialKm = com.nevamind.meteorcare.logic.ServiceSchedule.latestRawKm(data),
            onConfirm = { km, date, _ -> vm.addReading(km, date); dialog = null },
            onDismiss = { dialog = null },
        )
        DialogKind.SERVICE -> LogDialog(
            title = "Log a service",
            confirmLabel = "Save",
            showNote = true,
            initialKm = com.nevamind.meteorcare.logic.ServiceSchedule.latestRawKm(data),
            onConfirm = { km, date, note -> vm.addService(km, date, note); dialog = null },
            onDismiss = { dialog = null },
        )
        null -> Unit
    }
}

private enum class DialogKind { KM, SERVICE }
