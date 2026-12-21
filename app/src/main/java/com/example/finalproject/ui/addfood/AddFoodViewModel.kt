package com.example.finalproject.ui.addfood

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.local.FoodDao
import com.example.finalproject.data.local.FoodEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddFoodViewModel @Inject constructor(
    private val foodDao: FoodDao
) : ViewModel() {

    fun addFood(
        name: String,
        protein: Double,
        fat: Double,
        carbs: Double,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val minId = foodDao.minId()
            // Если таблица пуста -> 0; если есть 1,2,3 (API) -> 0; если уже есть 0 -> -1, -2...
            val newId = if (minId == null) 0 else minId - 1

            foodDao.insert(
                FoodEntity(
                    id = newId,
                    name = name,
                    protein = protein,
                    fat = fat,
                    carbs = carbs
                )
            )
            onDone()
        }
    }
}