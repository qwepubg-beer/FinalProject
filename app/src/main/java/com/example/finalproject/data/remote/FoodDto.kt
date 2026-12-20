package com.example.finalproject.data.remote

import com.example.finalproject.data.local.FoodEntity
import com.squareup.moshi.Json

data class FoodDto(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "protein") val protein: Double,
    @Json(name = "fat") val fat: Double,
    @Json(name = "carbs") val carbs: Double
)

fun FoodDto.toEntity() = FoodEntity(
    id = id,
    name = name,
    protein = protein,
    fat = fat,
    carbs = carbs
)