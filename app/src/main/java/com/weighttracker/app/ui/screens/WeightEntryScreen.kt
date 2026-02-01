package com.weighttracker.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.weighttracker.app.data.WeightEntry
import com.weighttracker.app.data.WeightUnit
import com.weighttracker.app.ui.components.AppTopBar
import com.weighttracker.app.ui.components.BottomNavBar
import com.weighttracker.app.ui.navigation.Screen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightEntryScreen(
    weightRepository: com.weighttracker.app.data.WeightRepository,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onNavigate: (Screen) -> Unit
) {
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var weightInput by remember { mutableStateOf("") }
    var selectedUnit by remember { mutableStateOf(WeightUnit.KG) }
    var showDatePicker by remember { mutableStateOf(false) }
    val preferences by weightRepository.userPreferences.collectAsState(initial = com.weighttracker.app.data.UserPreferences())
    val displayUnit = preferences.defaultUnit

    LaunchedEffect(Unit) {
        selectedUnit = displayUnit
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate,
        initialDisplayMode = DisplayMode.Picker
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDate = it }
                    showDatePicker = false
                }) {
                    Text("OK", color = MaterialTheme.colorScheme.primary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = { AppTopBar() },
        bottomBar = { BottomNavBar(Screen.Dashboard, onNavigate) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            Text(
                text = "New Weight Entry",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Date picker
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                            .format(Date(selectedDate))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weight input
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                            weightInput = newValue
                        }
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("Weight") },
                    singleLine = true
                )
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedUnit.name.lowercase(),
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .menuAnchor()
                            .width(80.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("kg") },
                            onClick = {
                                selectedUnit = WeightUnit.KG
                                expanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("lbs") },
                            onClick = {
                                selectedUnit = WeightUnit.LBS
                                expanded = false
                            }
                        )
                    }
                }
            }

            // Numeric keypad
            Spacer(modifier = Modifier.height(32.dp))
            NumericKeypad(
                onDigit = { weightInput += it },
                onDecimal = { if (!weightInput.contains('.')) weightInput += "." },
                onBackspace = { if (weightInput.isNotEmpty()) weightInput = weightInput.dropLast(1) }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val weight = weightInput.toDoubleOrNull() ?: 0.0
                        if (weight > 0) {
                            weightRepository.addEntry(
                                WeightEntry(
                                    id = System.currentTimeMillis(),
                                    weight = weight,
                                    unit = selectedUnit,
                                    timestamp = selectedDate
                                )
                            )
                            onSave()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }
            }
        }
    }
}

@Composable
private fun NumericKeypad(
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onBackspace: () -> Unit
) {
    val buttons = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "⌫")
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        buttons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { key ->
                    val modifier = Modifier.weight(1f)
                    when (key) {
                        "." -> KeypadButton(modifier, key) { onDecimal() }
                        "⌫" -> KeypadButton(modifier, key) { onBackspace() }
                        else -> KeypadButton(modifier, key) { onDigit(key) }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    modifier: Modifier,
    label: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.aspectRatio(1.5f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(label, style = MaterialTheme.typography.titleLarge)
    }
}
