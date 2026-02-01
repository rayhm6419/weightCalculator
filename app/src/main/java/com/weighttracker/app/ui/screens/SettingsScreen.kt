package com.weighttracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.weighttracker.app.data.UserPreferences
import com.weighttracker.app.data.WeightUnit
import com.weighttracker.app.ui.components.AppTopBar
import com.weighttracker.app.ui.components.BottomNavBar
import com.weighttracker.app.ui.components.PrimaryButton
import com.weighttracker.app.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    weightRepository: com.weighttracker.app.data.WeightRepository,
    onSave: () -> Unit,
    onNavigate: (Screen) -> Unit
) {
    var goalWeight by remember { mutableStateOf(weightRepository.getPreferences().goalWeight.toString().takeIf { it != "0.0" } ?: "") }
    var targetDate by remember { mutableStateOf(weightRepository.getPreferences().targetDate) }
    var gender by remember { mutableStateOf(weightRepository.getPreferences().gender) }
    var heightFeet by remember { mutableStateOf(weightRepository.getPreferences().heightFeet.toString().takeIf { it != "0" } ?: "") }
    var heightInches by remember { mutableStateOf(weightRepository.getPreferences().heightInches.toString().takeIf { it != "0" } ?: "") }
    var weightUnit by remember { mutableStateOf(weightRepository.getPreferences().defaultUnit) }
    var pushNotifications by remember { mutableStateOf(weightRepository.getPreferences().pushNotifications) }
    var dailyReminders by remember { mutableStateOf(weightRepository.getPreferences().dailyReminders) }
    var reminderTime by remember { mutableStateOf(weightRepository.getPreferences().reminderTime) }
    var goalUnit by remember { mutableStateOf(weightRepository.getPreferences().goalWeightUnit) }

    Scaffold(
        topBar = { AppTopBar() },
        bottomBar = { BottomNavBar(Screen.Settings, onNavigate) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Personal Goals
            Text(
                text = "Personal Goals",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Set your weight goals and preferences",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = goalWeight,
                    onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) goalWeight = it },
                    label = { Text("Goal Weight") },
                    modifier = Modifier.weight(1f)
                )
                var unitExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = unitExpanded,
                    onExpandedChange = { unitExpanded = it }
                ) {
                    OutlinedTextField(
                        value = goalUnit.name.lowercase(),
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .menuAnchor()
                            .width(80.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) }
                    )
                    ExposedDropdownMenu(
                        expanded = unitExpanded,
                        onDismissRequest = { unitExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("lbs") },
                            onClick = { goalUnit = WeightUnit.LBS; unitExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("kg") },
                            onClick = { goalUnit = WeightUnit.KG; unitExpanded = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = targetDate,
                onValueChange = { targetDate = it },
                label = { Text("Target Date (MM/DD/YYYY)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            var genderExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = genderExpanded,
                onExpandedChange = { genderExpanded = it }
            ) {
                OutlinedTextField(
                    value = gender.ifEmpty { "Select gender" },
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) }
                )
                ExposedDropdownMenu(
                    expanded = genderExpanded,
                    onDismissRequest = { genderExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Male") },
                        onClick = { gender = "Male"; genderExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Female") },
                        onClick = { gender = "Female"; genderExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Other") },
                        onClick = { gender = "Other"; genderExpanded = false }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = heightFeet,
                    onValueChange = { if (it.isEmpty() || it.all { c -> c.isDigit() }) heightFeet = it },
                    label = { Text("Feet") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = heightInches,
                    onValueChange = { if (it.isEmpty() || it.all { c -> c.isDigit() }) heightInches = it },
                    label = { Text("Inches") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // App Preferences
            Text(
                text = "App Preferences",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text("Weight Units", style = MaterialTheme.typography.bodyLarge)
            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    RadioButton(
                        selected = weightUnit == WeightUnit.LBS,
                        onClick = { weightUnit = WeightUnit.LBS }
                    )
                    Text("lbs", modifier = Modifier.padding(start = 8.dp))
                }
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    RadioButton(
                        selected = weightUnit == WeightUnit.KG,
                        onClick = { weightUnit = WeightUnit.KG }
                    )
                    Text("kg", modifier = Modifier.padding(start = 8.dp))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Push Notifications")
                Switch(
                    checked = pushNotifications,
                    onCheckedChange = { pushNotifications = it }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Daily Reminders")
                Switch(
                    checked = dailyReminders,
                    onCheckedChange = { dailyReminders = it }
                )
            }

            if (dailyReminders) {
                OutlinedTextField(
                    value = reminderTime,
                    onValueChange = { reminderTime = it },
                    label = { Text("Reminder Time") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Save Changes",
                onClick = {
                    weightRepository.savePreferences(
                        UserPreferences(
                            defaultUnit = weightUnit,
                            goalWeight = goalWeight.toDoubleOrNull() ?: 0.0,
                            goalWeightUnit = goalUnit,
                            targetDate = targetDate,
                            gender = gender,
                            heightFeet = heightFeet.toIntOrNull() ?: 0,
                            heightInches = heightInches.toIntOrNull() ?: 0,
                            pushNotifications = pushNotifications,
                            dailyReminders = dailyReminders,
                            reminderTime = reminderTime
                        )
                    )
                    onSave()
                }
            )
        }
    }
}
