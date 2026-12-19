package com.example.yusufsy_3tib.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.model.Destinasi
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.FragmentDetailInformasiBinding
import com.example.yusufsy_3tib.util.Konstanta
import kotlinx.coroutines.launch

class InformasiFragment : Fragment() {
    private var _binding: FragmentDetailInformasiBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailInformasiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val slug = requireActivity().intent.getStringExtra(Konstanta.EXTRA_SLUG) ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val destinasi = WisataRepository(requireContext().applicationContext)
                .cariDestinasi(slug) ?: return@launch

            binding.tvDeskripsi.text = destinasi.deskripsi.ifBlank { getString(R.string.deskripsi_kosong) }
            binding.tvAlamat.text = listOf(destinasi.lokasi, destinasi.namaDaerah)
                .filter { it.isNotBlank() }
                .joinToString(", ")
            binding.tvKoordinat.text =
                getString(R.string.koordinat_format, destinasi.latitude, destinasi.longitude)
            binding.btnPetunjukArah.setOnClickListener { bukaPetunjukArah(destinasi) }
        }
    }

    // Membuka aplikasi peta ke titik destinasi. Bila tidak ada aplikasi peta, buka lewat browser.
    private fun bukaPetunjukArah(destinasi: Destinasi) {
        val titik = "${destinasi.latitude},${destinasi.longitude}"
        val uriPeta = Uri.parse("geo:0,0?q=$titik(${Uri.encode(destinasi.nama)})")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uriPeta))
        } catch (e: ActivityNotFoundException) {
            val uriWeb = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$titik")
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uriWeb))
            } catch (e2: ActivityNotFoundException) {
                Toast.makeText(requireContext(), R.string.peta_tidak_ada, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
