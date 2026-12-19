package com.example.yusufsy_3tib.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.util.muatGambar

// Satu halaman = satu foto yang bisa digeser
class FotoDetailAdapter(private val daftarUrl: List<String>) :
    RecyclerView.Adapter<FotoDetailAdapter.FotoViewHolder>() {

    class FotoViewHolder(val gambar: ImageView) : RecyclerView.ViewHolder(gambar)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FotoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_foto_detail, parent, false) as ImageView
        return FotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: FotoViewHolder, position: Int) {
        holder.gambar.muatGambar(daftarUrl[position])
    }

    override fun getItemCount(): Int = daftarUrl.size
}
