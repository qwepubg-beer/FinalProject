package com.example.finalproject.ui.foodlist

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.local.EatenFoodDao
import com.example.finalproject.data.local.EatenFoodEntity
import com.example.finalproject.data.local.FoodDao
import com.example.finalproject.data.local.FoodEntity
import com.example.finalproject.data.local.FoodSort
import com.example.finalproject.data.remote.toEntity
import com.example.finalproject.data.repository.FoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FoodListViewModel @Inject constructor(
    private val foodDao: FoodDao,
    private val eatenDao: EatenFoodDao,
    private val repository: FoodRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _sort = MutableStateFlow(FoodSort.PROTEIN)

    val foods: StateFlow<List<FoodEntity>> =
        combine(_query, _sort) { q, s -> q to s }
            .flatMapLatest { (q, s) ->
                when (s) {
                    FoodSort.PROTEIN -> foodDao.searchByProtein(q)
                    FoodSort.FAT     -> foodDao.searchByFat(q)
                    FoodSort.CARBS   -> foodDao.searchByCarbs(q)
                    FoodSort.NAME    -> foodDao.searchByName(q)
                }
            }
            .catch { e ->
                Log.e("FoodListVM", "Ошибка чтения Room", e)
                emit(emptyList())
            }
            .onEach { list ->
                Log.d("FoodListVM", "Room emit: size=${list.size}, query=${_query.value}, sort=${_sort.value}")
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refreshFromApi()
    }

    fun onQueryChange(query: String) { _query.value = query }

    fun onSortChange(sort: FoodSort) { _sort.value = sort }

    fun refreshFromApi() {
        viewModelScope.launch {
            try {
                Log.d("FoodListVM", "Запрос к API: ${com.example.finalproject.BuildConfig.API_BASE_URL}api/food")
                val remote = repository.fetchFoods()
                Log.d("FoodListVM", "API вернул: size=${remote.size}, data=$remote")
                if (remote.isNotEmpty()) {
                    foodDao.insertAll(remote.map { it.toEntity() })
                    Log.d("FoodListVM", "После вставки в Room: count=${foodDao.count()}")
                }
            } catch (e: Exception) {
                Log.e("FoodListVM", "Ошибка загрузки из API", e)
            }
        }
    }

    fun addToEaten(food: FoodEntity, grams: Double = 100.0) {
        viewModelScope.launch {
            eatenDao.insert(
                EatenFoodEntity(
                    foodName = food.name,
                    protein = food.protein,
                    fat = food.fat,
                    carbs = food.carbs,
                    grams = grams,
                    date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                )
            )
        }
    }
}