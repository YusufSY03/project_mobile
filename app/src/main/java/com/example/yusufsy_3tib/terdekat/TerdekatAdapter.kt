package com.example.yusufsy_3tib.terdekat

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.yusufsy_3tib.data.model.DestinasiJarak
import com.example.yusufsy_3tib.databinding.ItemTerdekatBinding
import com.example.yusufsy_3tib.util.JarakUtil
import com.example.yusufsy_3tib.util.KategoriUtil
import com.example.yusufsy_3tib.util.Navigasi
import com.example.yusufsy_3tib.util.muatGambar

class TerdekatAdapter(
    private val daftar: List<DestinasiJarak>
) : RecyclerView.Adapter<TerdekatAdapter.TerdekatViewHolder>() {

    class TerdekatViewHolder(val binding: ItemTerdekatBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TerdekatViewHolder {
        val binding = ItemTerdekatBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TerdekatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TerdekatViewHolder, position: Int) {
        val item = daftar[position]
        val data = item.destinasi
        val context = holder.itemView.context

        with(holder.binding) {
            imgDestinasi.muatGambar(data.fotoUtama)
            tvNamaDestinasi.text = data.nama
            tvKategori.text = data.kategori
            tvKategori.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, KategoriUtil.warnaLatar(data.kategori)))
            tvKategori.setTextColor(ContextCompat.getColor(context, KategoriUtil.warnaTeks(data.kategori)))
            tvJarak.text = JarakUtil.formatJarak(item.jarakMeter)
            root.setOnClickListener { Navigasi.bukaDetail(context, data) }
        }
    }

    override fun getItemCount(): Int = daftar.size
}
