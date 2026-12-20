package com.example.yusufsy_3tib.wishlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.daerah.DestinasiCardAdapter
import com.example.yusufsy_3tib.data.local.AppDatabase
import com.example.yusufsy_3tib.data.model.Destinasi
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.FragmentWishlistBinding
import com.example.yusufsy_3tib.util.Navigasi
import com.example.yusufsy_3tib.util.Sesi
import kotlinx.coroutines.launch

class WishlistFragment : Fragment() {
    private var _binding: FragmentWishlistBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private lateinit var repo: WisataRepository
    private lateinit var adapter: DestinasiCardAdapter
    private var daftarBookmark: List<Destinasi> = emptyList()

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
        repo = WisataRepository(requireContext().applicationContext)

        adapter = DestinasiCardAdapter(emptyList()) { Navigasi.bukaDetail(requireContext(), it) }
        binding.rvDestinasi.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDestinasi.adapter = adapter

        // Filter kategori menggunakan ChipGroup
        binding.chipGroupKategori.setOnCheckedStateChangeListener { _, _ -> tampilkanDaftar() }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) muatBookmark()
    }

    // Ambil slug yang di-bookmark dari Room, lalu cocokkan dengan data destinasi
    private fun muatBookmark() {
        viewLifecycleOwner.lifecycleScope.launch {
            val slugTersimpan = db.bookmarkDao().getAllSlug(Sesi.userId(requireContext()))
            val semua = repo.daftarDestinasi().associateBy { it.slug }
            daftarBookmark = slugTersimpan.mapNotNull { semua[it] }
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

        adapter.perbarui(hasilFilter)

        if (hasilFilter.isEmpty()) {
            binding.tvKosong.setText(
                if (daftarBookmark.isEmpty()) R.string.wishlist_kosong
                else R.string.wishlist_kategori_kosong
            )
            binding.layoutKosong.visibility = View.VISIBLE
        } else {
            binding.layoutKosong.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
