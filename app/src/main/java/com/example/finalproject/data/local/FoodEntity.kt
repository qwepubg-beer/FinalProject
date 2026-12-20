package com.example.finalproject.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class FoodSort { PROTEIN, FAT, CARBS, NAME }

@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val protein: Double,
    val fat: Double,
    val carbs: Double
)