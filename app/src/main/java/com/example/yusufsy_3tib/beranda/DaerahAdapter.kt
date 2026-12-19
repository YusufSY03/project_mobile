package com.example.yusufsy_3tib.beranda

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.model.Daerah
import com.example.yusufsy_3tib.databinding.ItemDaerahBinding
import com.example.yusufsy_3tib.util.muatGambar

class DaerahAdapter(
    private val daftar: List<Daerah>,
    private val onKlik: (Daerah) -> Unit
) : RecyclerView.Adapter<DaerahAdapter.DaerahViewHolder>() {

    class DaerahViewHolder(val binding: ItemDaerahBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DaerahViewHolder {
        val binding = ItemDaerahBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DaerahViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DaerahViewHolder, position: Int) {
        val item = daftar[position]
        with(holder.binding) {
            imgSampul.muatGambar(item.sampul)
            tvNamaDaerah.text = item.nama
            tvJenis.text = item.jenis
            tvJumlah.text = root.context.getString(R.string.jumlah_destinasi, item.jumlahDestinasi)
            root.setOnClickListener { onKlik(item) }
        }
    }

    override fun getItemCount(): Int = daftar.size
}
