package com.example.finalproject.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "eaten_food")
data class EatenFoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val foodName: String,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val grams: Double,
    val date: String          // yyyy-MM-dd
) {
    val totalProtein: Double get() = protein * grams / 100.0
    val totalFat: Double get() = fat * grams / 100.0
    val totalCarbs: Double get() = carbs * grams / 100.0
}