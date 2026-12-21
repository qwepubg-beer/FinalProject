package com.example.finalproject.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {

    @Query("""
        SELECT * FROM foods 
        WHERE name LIKE '%' || :query || '%' 
        ORDER BY CASE WHEN id <= 0 THEN 0 ELSE 1 END ASC, protein DESC, id DESC
    """)
    fun searchByProtein(query: String): Flow<List<FoodEntity>>

    @Query("""
        SELECT * FROM foods 
        WHERE name LIKE '%' || :query || '%' 
        ORDER BY CASE WHEN id <= 0 THEN 0 ELSE 1 END ASC, fat DESC, id DESC
    """)
    fun searchByFat(query: String): Flow<List<FoodEntity>>

    @Query("""
        SELECT * FROM foods 
        WHERE name LIKE '%' || :query || '%' 
        ORDER BY CASE WHEN id <= 0 THEN 0 ELSE 1 END ASC, carbs DESC, id DESC
    """)
    fun searchByCarbs(query: String): Flow<List<FoodEntity>>

    @Query("""
        SELECT * FROM foods 
        WHERE name LIKE '%' || :query || '%' 
        ORDER BY CASE WHEN id <= 0 THEN 0 ELSE 1 END ASC, name ASC, id DESC
    """)
    fun searchByName(query: String): Flow<List<FoodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(foods: List<FoodEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(food: FoodEntity)

    @Query("SELECT COUNT(*) FROM foods")
    suspend fun count(): Int

    @Query("SELECT MIN(id) FROM foods")
    suspend fun minId(): Int?
}