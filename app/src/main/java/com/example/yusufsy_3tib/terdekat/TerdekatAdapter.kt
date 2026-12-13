package com.example.yusufsy_3tib.terdekat

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.yusufsy_3tib.data.model.DestinasiJarak
import com.example.yusufsy_3tib.databinding.ItemTerdekatBinding
import com.example.yusufsy_3tib.detail.DetailActivity
import com.example.yusufsy_3tib.util.JarakUtil
import com.example.yusufsy_3tib.util.Konstanta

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

        holder.binding.imgDestinasi.setImageResource(data.imageResId)
        holder.binding.tvNamaDestinasi.text = data.nama
        holder.binding.tvKategori.text = data.kategori
        holder.binding.tvJarak.text = JarakUtil.formatJarak(item.jarakMeter)

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra(Konstanta.EXTRA_NAMA, data.nama)
            intent.putExtra(Konstanta.EXTRA_DESKRIPSI, data.deskripsi)
            intent.putExtra(Konstanta.EXTRA_GAMBAR, data.imageResId)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = daftar.size
}
