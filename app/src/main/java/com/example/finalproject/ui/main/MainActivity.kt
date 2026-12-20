package com.example.finalproject.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finalproject.databinding.ActivityMainBinding
import com.example.finalproject.databinding.DialogGoalsBinding
import com.example.finalproject.ui.foodlist.FoodListActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private val vm: MainViewModel by viewModels()
    private lateinit var adapter: EatenAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        val fmt = SimpleDateFormat("d MMMM yyyy", Locale("ru"))
        b.tvDate.text = fmt.format(Date())

        adapter = EatenAdapter { item ->
            vm.delete(item)
            Toast.makeText(this, "Удалено: ${item.foodName}", Toast.LENGTH_SHORT).show()
        }
        b.rvEaten.layoutManager = LinearLayoutManager(this)
        b.rvEaten.adapter = adapter

        b.fabAddEaten.setOnClickListener {
            startActivity(Intent(this, FoodListActivity::class.java))
        }

        // Явная кнопка «Цель БЖУ»
        b.btnEditGoals.setOnClickListener {
            showGoalDialog()
        }

        // Долгий тап по карточке — тоже открывает диалог
        b.cardTotals.setOnLongClickListener {
            showGoalDialog()
            true
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.state.collect { st ->
                    adapter.submitList(st.eaten)
                    b.tvEmptyToday.visibility = if (st.eaten.isEmpty()) View.VISIBLE else View.GONE

                    b.tvProteinTotal.text = "%.1f / %d г".format(st.totalProtein, st.goals.protein)
                    b.tvFatTotal.text = "%.1f / %d г".format(st.totalFat, st.goals.fat)
                    b.tvCarbsTotal.text = "%.1f / %d г".format(st.totalCarbs, st.goals.carbs)

                    b.pbProtein.progress =
                        progressPercent(st.totalProtein, st.goals.protein)
                    b.pbFat.progress =
                        progressPercent(st.totalFat, st.goals.fat)
                    b.pbCarbs.progress =
                        progressPercent(st.totalCarbs, st.goals.carbs)
                }
            }
        }
    }

    private fun progressPercent(current: Double, goal: Int): Int {
        if (goal <= 0) return 0
        return ((current / goal) * 100).toInt().coerceIn(0, 100)
    }

    private fun showGoalDialog() {
        val db = DialogGoalsBinding.inflate(layoutInflater)
        val st = vm.state.value

        db.etGoalProtein.setText(st.goals.protein.toString())
        db.etGoalFat.setText(st.goals.fat.toString())
        db.etGoalCarbs.setText(st.goals.carbs.toString())

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Цель по БЖУ на день")
            .setView(db.root)
            .setPositiveButton("Сохранить", null) // переопределим ниже для валидации
            .setNegativeButton("Отмена", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val p = db.etGoalProtein.text?.toString()?.toIntOrNull()
                val f = db.etGoalFat.text?.toString()?.toIntOrNull()
                val c = db.etGoalCarbs.text?.toString()?.toIntOrNull()

                var valid = true
                if (p == null || p <= 0) {
                    db.tilGoalProtein.error = "Введите число больше 0"
                    valid = false
                } else db.tilGoalProtein.error = null

                if (f == null || f <= 0) {
                    db.tilGoalFat.error = "Введите число больше 0"
                    valid = false
                } else db.tilGoalFat.error = null

                if (c == null || c <= 0) {
                    db.tilGoalCarbs.error = "Введите число больше 0"
                    valid = false
                } else db.tilGoalCarbs.error = null

                if (valid) {
                    vm.setGoals(p!!, f!!, c!!)
                    Toast.makeText(this, "Цели обновлены", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }
}