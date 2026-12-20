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
            val newId = foodDao.maxId() + 1
            foodDao.insert(
                FoodEntity(id = newId, name = name, protein = protein, fat = fat, carbs = carbs)
            )
            onDone()
        }
    }
}