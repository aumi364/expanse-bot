package com.example.gz_hackathon.ui.add_expense

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.gz_hackathon.data.model.ExtractedItem
import com.example.gz_hackathon.databinding.ItemExtractedBinding

class ExtractedItemsAdapter(
    private var items: List<ExtractedItem>
) : RecyclerView.Adapter<ExtractedItemsAdapter.ItemViewHolder>() {

    inner class ItemViewHolder(val binding: ItemExtractedBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemExtractedBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvName.text = item.name
        holder.binding.tvPrice.text = "${item.price}"
        holder.binding.tvCount.text = "Qty: ${item.count}"
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<ExtractedItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
