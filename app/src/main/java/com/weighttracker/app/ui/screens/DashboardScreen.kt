package com.weighttracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.weighttracker.app.data.WeightEntry
import com.weighttracker.app.data.WeightUnit
import com.weighttracker.app.ui.components.AppTopBar
import com.weighttracker.app.ui.components.BottomNavBar
import com.weighttracker.app.ui.components.PrimaryButton
import com.weighttracker.app.ui.navigation.Screen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    weightRepository: com.weighttracker.app.data.WeightRepository,
    onAddEntry: () -> Unit,
    onViewHistory: () -> Unit,
    onSettings: () -> Unit,
    onNavigate: (Screen) -> Unit
) {
    val currentWeight by weightRepository.weightEntries.collectAsState(initial = emptyList())
    val preferences by weightRepository.userPreferences.collectAsState(initial = com.weighttracker.app.data.UserPreferences())
    val displayUnit = preferences.defaultUnit
    val latestEntry = currentWeight.maxByOrNull { it.timestamp }

    Scaffold(
        topBar = { AppTopBar() },
        bottomBar = { BottomNavBar(Screen.Dashboard, onNavigate) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Current Weight Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Current Weight",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = latestEntry?.let { entry ->
                            val displayWeight = convertWeight(entry.weight, entry.unit, displayUnit)
                            "${String.format("%.1f", displayWeight)} ${displayUnit.name.lowercase()}"
                        } ?: "-- ${displayUnit.name.lowercase()}",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = latestEntry?.let {
                            "Last updated: ${formatLastUpdated(it.timestamp)}"
                        } ?: "No entries yet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(text = "Add Weight Entry", onClick = onAddEntry)
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryButton(text = "View History", onClick = onViewHistory)
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryButton(text = "Settings", onClick = onSettings)
        }
    }
}

private fun convertWeight(weight: Double, from: WeightUnit, to: WeightUnit): Double {
    return if (from == to) weight
    else if (from == WeightUnit.KG && to == WeightUnit.LBS) weight * 2.205
    else weight / 2.205
}

private fun formatLastUpdated(timestamp: Long): String {
    val date = Date(timestamp)
    val today = Calendar.getInstance()
    val entryDate = Calendar.getInstance().apply { timeInMillis = timestamp }
    return if (today.get(Calendar.DATE) == entryDate.get(Calendar.DATE) &&
        today.get(Calendar.MONTH) == entryDate.get(Calendar.MONTH) &&
        today.get(Calendar.YEAR) == entryDate.get(Calendar.YEAR)
    ) {
        SimpleDateFormat("Today, h:mm a", Locale.getDefault()).format(date)
    } else {
        SimpleDateFormat("MMM d, yyyy, h:mm a", Locale.getDefault()).format(date)
    }
}
