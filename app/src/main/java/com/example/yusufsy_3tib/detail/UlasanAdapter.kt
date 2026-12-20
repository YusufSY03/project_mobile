package com.example.yusufsy_3tib.detail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.yusufsy_3tib.data.remote.dto.UlasanDto
import com.example.yusufsy_3tib.databinding.ItemDetailUlasanBinding
import com.example.yusufsy_3tib.util.FotoProfil
import com.example.yusufsy_3tib.util.TanggalUtil

class UlasanAdapter(
    private val bisaHapus: (UlasanDto) -> Boolean,
    private val onHapus: (UlasanDto) -> Unit
) : RecyclerView.Adapter<UlasanAdapter.UlasanViewHolder>() {

    private var daftar: List<UlasanDto> = emptyList()

    inner class UlasanViewHolder(val binding: ItemDetailUlasanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UlasanViewHolder {
        val binding = ItemDetailUlasanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UlasanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UlasanViewHolder, position: Int) {
        val item = daftar[position]
        val nama = item.namaPengunjung?.takeIf { it.isNotBlank() } ?: "Pengunjung"
        with(holder.binding) {
            tvInisial.text = nama.first().uppercaseChar().toString()
            // Foto penulis (bila ada di HP ini). Visibility selalu diatur ulang karena item didaur ulang.
            val context = root.context
            val idPenulis = item.penggunaId
            if (idPenulis != null && FotoProfil.ada(context, idPenulis)) {
                imgFotoPengunjung.visibility = View.VISIBLE
                tvInisial.visibility = View.INVISIBLE
                FotoProfil.tampilkan(context, idPenulis, imgFotoPengunjung)
            } else {
                Glide.with(imgFotoPengunjung).clear(imgFotoPengunjung)
                imgFotoPengunjung.visibility = View.GONE
                tvInisial.visibility = View.VISIBLE
            }
            tvNamaPengunjung.text = nama
            tvRating.text = item.rating.toString()
            tvTanggal.text = TanggalUtil.formatIso(item.createdAt)
            tvKomentar.text = item.komentar.orEmpty()
            btnHapus.visibility = if (bisaHapus(item)) View.VISIBLE else View.GONE
            btnHapus.setOnClickListener { onHapus(item) }
        }
    }

    override fun getItemCount(): Int = daftar.size

    fun perbarui(baru: List<UlasanDto>) {
        daftar = baru
        notifyDataSetChanged()
    }
}
