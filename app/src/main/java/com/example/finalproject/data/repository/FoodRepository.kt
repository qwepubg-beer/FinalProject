package com.example.finalproject.data.repository

import com.example.finalproject.data.remote.FoodApi
import com.example.finalproject.data.remote.FoodDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FoodRepository @Inject constructor(
    private val api: FoodApi
) {
    suspend fun fetchFoods(): List<FoodDto> = api.getFoods()
}