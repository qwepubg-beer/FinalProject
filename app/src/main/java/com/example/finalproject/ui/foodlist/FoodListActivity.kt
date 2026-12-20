package com.example.finalproject.ui.foodlist

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finalproject.data.local.FoodEntity
import com.example.finalproject.data.local.FoodSort
import com.example.finalproject.databinding.ActivityFoodListBinding
import com.example.finalproject.databinding.DialogAddEatenBinding
import com.example.finalproject.ui.addfood.AddFoodActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FoodListActivity : AppCompatActivity() {

    private lateinit var b: ActivityFoodListBinding
    private val vm: FoodListViewModel by viewModels()
    private lateinit var adapter: FoodAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityFoodListBinding.inflate(layoutInflater)
        setContentView(b.root)

        adapter = FoodAdapter { food ->
            showAddEatenDialog(food)
        }
        b.rvFoods.layoutManager = LinearLayoutManager(this)
        b.rvFoods.adapter = adapter

        b.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                vm.onQueryChange(s.toString())
            }
            override fun afterTextChanged(s: Editable) {}
        })

        b.chipGroupSort.setOnCheckedChangeListener { _, checkedId ->
            val sort = when (checkedId) {
                b.chipFat.id   -> FoodSort.FAT
                b.chipCarbs.id -> FoodSort.CARBS
                b.chipName.id  -> FoodSort.NAME
                else           -> FoodSort.PROTEIN
            }
            vm.onSortChange(sort)
        }

        b.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddFoodActivity::class.java))
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.foods.collect { list ->
                    adapter.submitList(list)
                    b.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun showAddEatenDialog(food: FoodEntity) {
        val db = DialogAddEatenBinding.inflate(layoutInflater)
        db.tvDialogFoodInfo.text =
            "${food.name}: Б %.1f / Ж %.1f / У %.1f на 100 г".format(food.protein, food.fat, food.carbs)
        db.etGrams.setText("100")
        db.etGrams.setSelection(db.etGrams.text?.length ?: 0)

        MaterialAlertDialogBuilder(this)
            .setTitle("Добавить в съеденное")
            .setView(db.root)
            .setPositiveButton("Добавить") { _, _ ->
                val raw = db.etGrams.text?.toString()?.trim()?.replace(',', '.').orEmpty()
                val grams = raw.toDoubleOrNull()
                if (grams == null || grams <= 0.0) {
                    Toast.makeText(this, "Введите корректное количество грамм", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                vm.addToEaten(food, grams)
                Toast.makeText(this, "Добавлено: ${food.name} (${formatGrams(grams)} г)", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun formatGrams(grams: Double): String =
        if (grams % 1.0 == 0.0) grams.toInt().toString() else "%.1f".format(grams)
}