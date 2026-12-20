package com.example.finalproject.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.finalproject.data.local.EatenFoodEntity
import com.example.finalproject.databinding.ItemFoodBinding

class EatenAdapter(
    private val onLongClick: (EatenFoodEntity) -> Unit
) : ListAdapter<EatenFoodEntity, EatenAdapter.VH>(DIFF) {

    inner class VH(val b: ItemFoodBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        with(holder.b) {
            val gramsText = if (item.grams % 1.0 == 0.0) item.grams.toInt().toString() else "%.1f".format(item.grams)
            tvFoodName.text = "${item.foodName} ($gramsText г)"
            tvProtein.text = "Б: %.1f".format(item.totalProtein)
            tvFat.text = "Ж: %.1f".format(item.totalFat)
            tvCarbs.text = "У: %.1f".format(item.totalCarbs)
            root.setOnLongClickListener {
                onLongClick(item)
                true
            }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<EatenFoodEntity>() {
            override fun areItemsTheSame(a: EatenFoodEntity, b: EatenFoodEntity) = a.id == b.id
            override fun areContentsTheSame(a: EatenFoodEntity, b: EatenFoodEntity) = a == b
        }
    }
}