package com.example.yusufsy_3tib.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.yusufsy_3tib.data.model.Destinasi
import com.example.yusufsy_3tib.databinding.ItemAdminDestinasiBinding

class AdminAdapter(
    private val onUbah: (Destinasi) -> Unit,
    private val onHapus: (Destinasi) -> Unit
) : RecyclerView.Adapter<AdminAdapter.AdminViewHolder>() {

    private var daftar: List<Destinasi> = emptyList()

    class AdminViewHolder(val binding: ItemAdminDestinasiBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminViewHolder {
        val binding = ItemAdminDestinasiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AdminViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminViewHolder, position: Int) {
        val item = daftar[position]
        with(holder.binding) {
            tvNama.text = item.nama
            tvInfo.text = "${item.kategori} · ${item.namaDaerah}"
            root.setOnClickListener { onUbah(item) }
            btnUbah.setOnClickListener { onUbah(item) }
            btnHapus.setOnClickListener { onHapus(item) }
        }
    }

    override fun getItemCount(): Int = daftar.size

    fun perbarui(baru: List<Destinasi>) {
        daftar = baru
        notifyDataSetChanged()
    }
}
