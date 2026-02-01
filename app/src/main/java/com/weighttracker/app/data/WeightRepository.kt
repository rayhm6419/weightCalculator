package com.weighttracker.app.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.builtins.ListSerializer

class WeightRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    private val _weightEntries = MutableStateFlow(loadEntries())
    val weightEntries: Flow<List<WeightEntry>> = _weightEntries.asStateFlow()

    private val _userPreferences = MutableStateFlow(loadPreferences())
    val userPreferences: Flow<UserPreferences> = _userPreferences.asStateFlow()

    fun getEntries(): List<WeightEntry> = _weightEntries.value

    fun getCurrentWeight(): WeightEntry? = _weightEntries.value.maxByOrNull { it.timestamp }

    fun addEntry(entry: WeightEntry) {
        _weightEntries.update { entries ->
            val newList = (entries + entry).sortedByDescending { it.timestamp }
            saveEntries(newList)
            newList
        }
    }

    fun getEntriesWithChange(): List<Pair<WeightEntry, Double?>> {
        val entries = _weightEntries.value.sortedByDescending { it.timestamp }
        return entries.mapIndexed { index, entry ->
            val previous = entries.getOrNull(index + 1)
            val change = previous?.let { prev ->
                convertToSameUnit(entry.weight, entry.unit) - convertToSameUnit(prev.weight, prev.unit)
            }
            entry to change
        }
    }

    private fun convertToSameUnit(weight: Double, unit: WeightUnit): Double {
        return if (unit == WeightUnit.LBS) weight else weight * 2.205
    }

    fun savePreferences(preferences: UserPreferences) {
        _userPreferences.update {
            savePreferencesToStore(preferences)
            preferences
        }
    }

    fun getPreferences(): UserPreferences = _userPreferences.value

    private fun loadEntries(): List<WeightEntry> {
        val jsonStr = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
        return try {
            json.decodeFromString(ListSerializer(WeightEntry.serializer()), jsonStr)
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveEntries(entries: List<WeightEntry>) {
        prefs.edit()
            .putString(KEY_ENTRIES, json.encodeToString(ListSerializer(WeightEntry.serializer()), entries))
            .apply()
    }

    private fun loadPreferences(): UserPreferences {
        val jsonStr = prefs.getString(KEY_PREFERENCES, null) ?: return UserPreferences()
        return try {
            json.decodeFromString<UserPreferences>(jsonStr)
        } catch (e: Exception) {
            UserPreferences()
        }
    }

    private fun savePreferencesToStore(preferences: UserPreferences) {
        prefs.edit()
            .putString(KEY_PREFERENCES, json.encodeToString(preferences))
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "weight_tracker_prefs"
        private const val KEY_ENTRIES = "weight_entries"
        private const val KEY_PREFERENCES = "user_preferences"
    }
}
