package com.example.finalproject.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "goals")

data class Goals(
    val protein: Int,
    val fat: Int,
    val carbs: Int
)

@Singleton
class GoalsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val KEY_PROTEIN = intPreferencesKey("protein_goal")
    private val KEY_FAT = intPreferencesKey("fat_goal")
    private val KEY_CARBS = intPreferencesKey("carbs_goal")

    val goals: Flow<Goals> = context.dataStore.data.map { prefs ->
        Goals(
            protein = prefs[KEY_PROTEIN] ?: 150,
            fat = prefs[KEY_FAT] ?: 70,
            carbs = prefs[KEY_CARBS] ?: 200
        )
    }

    suspend fun setGoals(protein: Int, fat: Int, carbs: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_PROTEIN] = protein
            prefs[KEY_FAT] = fat
            prefs[KEY_CARBS] = carbs
        }
    }
}