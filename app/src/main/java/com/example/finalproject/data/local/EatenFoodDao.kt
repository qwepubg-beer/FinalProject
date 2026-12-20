package com.example.finalproject.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EatenFoodDao {

    @Query("SELECT * FROM eaten_food WHERE date = :date ORDER BY id DESC")
    fun getByDate(date: String): Flow<List<EatenFoodEntity>>

    @Insert
    suspend fun insert(eaten: EatenFoodEntity)

    @Delete
    suspend fun delete(eaten: EatenFoodEntity)
}