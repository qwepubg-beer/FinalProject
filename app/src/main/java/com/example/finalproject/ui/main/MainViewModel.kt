package com.example.finalproject.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.local.EatenFoodDao
import com.example.finalproject.data.local.EatenFoodEntity
import com.example.finalproject.data.repository.Goals
import com.example.finalproject.data.repository.GoalsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class TodayUiState(
    val eaten: List<EatenFoodEntity> = emptyList(),
    val totalProtein: Double = 0.0,
    val totalFat: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val goals: Goals = Goals(150, 70, 200)
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val eatenDao: EatenFoodDao,
    private val goalsRepository: GoalsRepository
) : ViewModel() {

    private val today: String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val state: StateFlow<TodayUiState> =
        combine(eatenDao.getByDate(today), goalsRepository.goals) { eaten, goals ->
            TodayUiState(
                eaten = eaten,
                totalProtein = eaten.sumOf { it.totalProtein },
                totalFat = eaten.sumOf { it.totalFat },
                totalCarbs = eaten.sumOf { it.totalCarbs },
                goals = goals
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TodayUiState())

    fun delete(eaten: EatenFoodEntity) {
        viewModelScope.launch { eatenDao.delete(eaten) }
    }

    fun setGoals(protein: Int, fat: Int, carbs: Int) {
        viewModelScope.launch { goalsRepository.setGoals(protein, fat, carbs) }
    }
}