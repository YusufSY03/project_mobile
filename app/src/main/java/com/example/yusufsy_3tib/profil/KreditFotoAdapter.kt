package com.example.yusufsy_3tib.profil

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.databinding.ItemKreditFotoBinding

data class KreditFoto(
    val judul: String,
    val keterangan: String,
    val fotografer: String,
    val lisensi: String,
    val link: String
)

class KreditFotoAdapter(private val daftar: List<KreditFoto>) :
    RecyclerView.Adapter<KreditFotoAdapter.KreditViewHolder>() {

    class KreditViewHolder(val binding: ItemKreditFotoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KreditViewHolder {
        val binding = ItemKreditFotoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return KreditViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KreditViewHolder, position: Int) {
        val item = daftar[position]
        val context = holder.itemView.context
        val tidakTahu = "Tidak diketahui"
        with(holder.binding) {
            tvJudul.text = "${item.judul} (${item.keterangan})"
            tvInfo.text = context.getString(
                R.string.kredit_info,
                item.fotografer.ifBlank { tidakTahu },
                item.lisensi.ifBlank { tidakTahu }
            )
            val adaLink = item.link.startsWith("http")
            tvSumber.visibility = if (adaLink) View.VISIBLE else View.GONE
            root.isClickable = adaLink
            root.setOnClickListener {
                if (adaLink) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.link)))
                    } catch (e: ActivityNotFoundException) {
                        // Tidak ada browser: abaikan
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int = daftar.size
}
