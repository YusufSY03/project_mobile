package com.example.yusufsy_3tib.wishlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.daerah.DestinasiAdapter
import com.example.yusufsy_3tib.data.dummy.semuaDestinasi
import com.example.yusufsy_3tib.data.local.AppDatabase
import com.example.yusufsy_3tib.data.model.DestinasiModel
import com.example.yusufsy_3tib.databinding.FragmentWishlistBinding
import kotlinx.coroutines.launch

class WishlistFragment : Fragment() {
    private var _binding: FragmentWishlistBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var daftarBookmark: List<DestinasiModel> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWishlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getInstance(requireContext())

        // Filter kategori menggunakan ChipGroup
        binding.chipGroupKategori.setOnCheckedStateChangeListener { _, _ ->
            tampilkanDaftar()
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) muatBookmark()
    }

    // Ambil nama destinasi yang di-bookmark dari Room, lalu cocokkan dengan data destinasi
    private fun muatBookmark() {
        viewLifecycleOwner.lifecycleScope.launch {
            val namaTersimpan = db.bookmarkDao().getAllNama()
            daftarBookmark = namaTersimpan.mapNotNull { nama ->
                semuaDestinasi.find { it.nama == nama }
            }
            tampilkanDaftar()
        }
    }

    private fun tampilkanDaftar() {
        val hasilFilter = when (binding.chipGroupKategori.checkedChipId) {
            R.id.chipAlam -> daftarBookmark.filter { it.kategori == "Alam" }
            R.id.chipSejarah -> daftarBookmark.filter { it.kategori == "Sejarah" }
            R.id.chipBudaya -> daftarBookmark.filter { it.kategori == "Budaya" }
            else -> daftarBookmark
        }

        binding.lvDestinasi.adapter = DestinasiAdapter(requireContext(), hasilFilter)

        if (hasilFilter.isEmpty()) {
            binding.tvKosong.setText(
                if (daftarBookmark.isEmpty()) R.string.wishlist_kosong
                else R.string.wishlist_kategori_kosong
            )
            binding.tvKosong.visibility = View.VISIBLE
        } else {
            binding.tvKosong.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
