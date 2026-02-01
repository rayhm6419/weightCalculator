package com.weighttracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.weighttracker.app.data.WeightUnit
import com.weighttracker.app.ui.components.AppTopBar
import com.weighttracker.app.ui.components.BottomNavBar
import com.weighttracker.app.ui.components.PrimaryButton
import com.weighttracker.app.ui.navigation.Screen
import com.weighttracker.app.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    weightRepository: com.weighttracker.app.data.WeightRepository,
    onAddEntry: () -> Unit,
    onNavigate: (Screen) -> Unit
) {
    val entries by weightRepository.weightEntries.collectAsState(initial = emptyList())
    val entriesWithChange = remember(entries) { weightRepository.getEntriesWithChange() }
    val preferences by weightRepository.userPreferences.collectAsState(initial = com.weighttracker.app.data.UserPreferences())
    val displayUnit = preferences.defaultUnit

    Scaffold(
        topBar = { AppTopBar() },
        bottomBar = { BottomNavBar(Screen.History, onNavigate) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            Text(
                text = "Weight History",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Your weight tracking journey over time",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            PrimaryButton(text = "Add Weight Entry", onClick = onAddEntry)

            Spacer(modifier = Modifier.height(16.dp))

            if (entriesWithChange.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text(
                        "No weight entries yet",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entriesWithChange) { (entry, change) ->
                        HistoryItem(
                            date = formatHistoryDate(entry.timestamp),
                            weight = convertAndFormat(entry.weight, entry.unit, displayUnit),
                            unit = displayUnit,
                            change = change
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryItem(
    date: String,
    weight: String,
    unit: WeightUnit,
    change: Double?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = date,
                    style = MaterialTheme.typography.bodyMedium
                )
                change?.let { delta ->
                    val sign = if (delta > 0) "+" else ""
                    val color = when {
                        delta > 0 -> MaterialTheme.colorScheme.error
                        delta < 0 -> AppColors.Success
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Text(
                        text = "$sign${String.format("%.1f", kotlin.math.abs(delta))} lbs from previous entry",
                        style = MaterialTheme.typography.bodySmall,
                        color = color
                    )
                }
            }
            Text(
                text = "$weight ${unit.name.lowercase()}",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

private fun formatHistoryDate(timestamp: Long): String {
    val date = Date(timestamp)
    val today = Calendar.getInstance()
    val entryDate = Calendar.getInstance().apply { timeInMillis = timestamp }
    return if (today.get(Calendar.DATE) == entryDate.get(Calendar.DATE) &&
        today.get(Calendar.MONTH) == entryDate.get(Calendar.MONTH) &&
        today.get(Calendar.YEAR) == entryDate.get(Calendar.YEAR)
    ) {
        "Today ${SimpleDateFormat("MMMM d, yyyy • h:mm a", Locale.getDefault()).format(date)}"
    } else {
        SimpleDateFormat("MMMM d, yyyy • h:mm a", Locale.getDefault()).format(date)
    }
}

private fun convertAndFormat(weight: Double, from: WeightUnit, to: WeightUnit): String {
    val converted = if (from == to) weight
    else if (from == WeightUnit.KG && to == WeightUnit.LBS) weight * 2.205
    else weight / 2.205
    return String.format("%.1f", converted)
}
