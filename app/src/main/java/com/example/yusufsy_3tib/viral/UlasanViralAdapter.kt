package com.example.yusufsy_3tib.viral

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.model.UlasanViral
import com.example.yusufsy_3tib.databinding.ItemUlasanViralBinding

class UlasanViralAdapter(
    private val onEdit: (UlasanViral) -> Unit,
    private val onDelete: (UlasanViral) -> Unit
) : RecyclerView.Adapter<UlasanViralAdapter.UlasanViewHolder>() {

    private val items = mutableListOf<UlasanViral>()

    class UlasanViewHolder(val binding: ItemUlasanViralBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): UlasanViewHolder {
        val binding = ItemUlasanViralBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UlasanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UlasanViewHolder, position: Int) {
        val ulasan = items[position]
        holder.binding.tvNamaPengunjung.text = ulasan.namaPengunjung
        holder.binding.tvRating.text =
            holder.itemView.context.getString(R.string.format_rating, ulasan.rating)
        holder.binding.tvKomentar.text = ulasan.komentar

        holder.binding.btnEdit.setOnClickListener { onEdit(ulasan) }
        holder.binding.btnDelete.setOnClickListener { onDelete(ulasan) }
    }

    override fun getItemCount(): Int = items.size

    fun updateUlasan(newList: List<UlasanViral>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}

