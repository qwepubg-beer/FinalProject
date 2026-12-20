package com.example.finalproject.data.remote

import retrofit2.http.GET

interface FoodApi {
    @GET("api/food")
    suspend fun getFoods(): List<FoodDto>
}