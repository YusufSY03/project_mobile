package com.example.yusufsy_3tib.daerah

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.yusufsy_3tib.data.model.Destinasi
import com.example.yusufsy_3tib.databinding.ItemDestinasiBinding
import com.example.yusufsy_3tib.util.KategoriUtil
import com.example.yusufsy_3tib.util.muatGambar

// Adapter daftar destinasi (RecyclerView) yang dipakai Daerah, Wishlist, dan Jelajah
class DestinasiCardAdapter(
    private var daftar: List<Destinasi>,
    private val onKlik: (Destinasi) -> Unit
) : RecyclerView.Adapter<DestinasiCardAdapter.DestinasiViewHolder>() {

    class DestinasiViewHolder(val binding: ItemDestinasiBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DestinasiViewHolder {
        val binding = ItemDestinasiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DestinasiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DestinasiViewHolder, position: Int) {
        val item = daftar[position]
        val context = holder.itemView.context
        with(holder.binding) {
            imgDestinasi.muatGambar(item.fotoUtama)
            tvNamaDestinasi.text = item.nama
            tvKategori.text = item.kategori
            tvKategori.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, KategoriUtil.warnaLatar(item.kategori)))
            tvKategori.setTextColor(ContextCompat.getColor(context, KategoriUtil.warnaTeks(item.kategori)))
            tvLokasi.text = item.lokasi.ifBlank { item.namaDaerah }
            root.rippleColor = ColorStateList.valueOf(
                ContextCompat.getColor(context, KategoriUtil.warnaTeks(item.kategori))
            ).withAlpha(40)
            root.setOnClickListener { onKlik(item) }
        }
    }

    override fun getItemCount(): Int = daftar.size

    fun perbarui(baru: List<Destinasi>) {
        daftar = baru
        notifyDataSetChanged()
    }
}
