package com.example.yusufsy_3tib.daerah

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.example.yusufsy_3tib.data.model.DestinasiModel
import com.example.yusufsy_3tib.databinding.ItemDaerahDestinasiBinding
import com.example.yusufsy_3tib.detail.DetailActivity
import com.example.yusufsy_3tib.util.Konstanta

class DestinasiAdapter(
    context: Context,
    private val destinasiList: List<DestinasiModel>
) : ArrayAdapter<DestinasiModel>(context, 0, destinasiList) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = ItemDaerahDestinasiBinding.inflate(LayoutInflater.from(context), parent, false)
        val view = binding.root

        val data = destinasiList[position]

        // Memuat gambar langsung dari file lokal drawable
        binding.imgDestinasi.setImageResource(data.imageResId)

        binding.tvNamaDestinasi.text = data.nama
        binding.tvDeskripsiDestinasi.text = data.deskripsi

        // Aksi klik pada item list
        view.setOnClickListener {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra(Konstanta.EXTRA_NAMA, data.nama)
            intent.putExtra(Konstanta.EXTRA_DESKRIPSI, data.deskripsi)
            intent.putExtra(Konstanta.EXTRA_GAMBAR, data.imageResId) // Mengirim ID resource gambar (Int)
            context.startActivity(intent)
        }

        return view
    }
}