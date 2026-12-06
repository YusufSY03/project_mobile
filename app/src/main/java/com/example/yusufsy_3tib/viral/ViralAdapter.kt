package com.example.yusufsy_3tib.viral

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.yusufsy_3tib.data.model.DestinasiViral
import com.example.yusufsy_3tib.databinding.ItemViralBinding

class ViralAdapter(
    private val onEdit: (DestinasiViral) -> Unit,
    private val onDelete: (DestinasiViral) -> Unit,
    private val onItemClick: (DestinasiViral) -> Unit
) : RecyclerView.Adapter<ViralAdapter.ViralViewHolder>() {

    private val items = mutableListOf<DestinasiViral>()

    class ViralViewHolder(val binding: ItemViralBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): ViralViewHolder {
        val binding = ItemViralBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViralViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViralViewHolder, position: Int) {
        val destinasi = items[position]
        holder.binding.tvNama.text = destinasi.nama
        holder.binding.tvLokasi.text = destinasi.lokasi
        holder.binding.tvKategori.text = destinasi.kategori
        holder.binding.tvDeskripsi.text = destinasi.deskripsi

        holder.itemView.setOnClickListener { onItemClick(destinasi) }
        holder.binding.btnEdit.setOnClickListener { onEdit(destinasi) }
        holder.binding.btnDelete.setOnClickListener { onDelete(destinasi) }
    }

    override fun getItemCount(): Int = items.size

    fun updateDestinasi(newList: List<DestinasiViral>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}

