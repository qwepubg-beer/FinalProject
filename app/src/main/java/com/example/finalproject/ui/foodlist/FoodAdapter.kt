package com.example.finalproject.ui.foodlist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.finalproject.data.local.FoodEntity
import com.example.finalproject.databinding.ItemFoodBinding

class FoodAdapter(
    private val onClick: (FoodEntity) -> Unit
) : ListAdapter<FoodEntity, FoodAdapter.VH>(DIFF) {

    inner class VH(val b: ItemFoodBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val food = getItem(position)
        with(holder.b) {
            tvFoodName.text = food.name
            tvProtein.text = "Б: %.1f".format(food.protein)
            tvFat.text = "Ж: %.1f".format(food.fat)
            tvCarbs.text = "У: %.1f".format(food.carbs)
            root.setOnClickListener { onClick(food) }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<FoodEntity>() {
            override fun areItemsTheSame(a: FoodEntity, b: FoodEntity) = a.id == b.id
            override fun areContentsTheSame(a: FoodEntity, b: FoodEntity) = a == b
        }
    }
}