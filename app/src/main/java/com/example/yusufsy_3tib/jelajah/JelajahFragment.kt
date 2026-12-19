package com.example.yusufsy_3tib.jelajah

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.daerah.DestinasiCardAdapter
import com.example.yusufsy_3tib.data.model.Destinasi
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.FragmentJelajahBinding
import com.example.yusufsy_3tib.util.Navigasi
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class JelajahFragment : Fragment() {
    private var _binding: FragmentJelajahBinding? = null
    private val binding get() = _binding!!
    private lateinit var repo: WisataRepository
    private lateinit var adapter: DestinasiCardAdapter
    private var semuaDestinasi: List<Destinasi> = emptyList()

    // Menyimpan slug daerah untuk tiap chip daerah (null = semua daerah)
    private val slugPerChip = mutableMapOf<Int, String?>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJelajahBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = WisataRepository(requireContext().applicationContext)

        adapter = DestinasiCardAdapter(emptyList()) { Navigasi.bukaDetail(requireContext(), it) }
        binding.rvHasil.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHasil.adapter = adapter

        binding.etCari.doAfterTextChanged { teks ->
            binding.btnHapusTeks.visibility = if (teks.isNullOrEmpty()) View.GONE else View.VISIBLE
            terapkanFilter()
        }
        binding.etCari.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                sembunyikanKeyboard()
                true
            } else {
                false
            }
        }
        binding.btnHapusTeks.setOnClickListener { binding.etCari.text?.clear() }
        binding.chipGroupKategori.setOnCheckedStateChangeListener { _, _ -> terapkanFilter() }
        binding.chipGroupDaerah.setOnCheckedStateChangeListener { _, _ -> terapkanFilter() }

        muatData()
    }

    private fun muatData() {
        viewLifecycleOwner.lifecycleScope.launch {
            var daftar = repo.daftarDestinasi()
            if (daftar.isEmpty()) {
                repo.sinkron()
                daftar = repo.daftarDestinasi()
            }
            semuaDestinasi = daftar
            buatChipDaerah()
            terapkanFilter()
        }
    }

    // Chip daerah dibuat dari data: "Semua" lalu satu chip per daerah
    private suspend fun buatChipDaerah() {
        binding.chipGroupDaerah.removeAllViews()
        slugPerChip.clear()

        val chipSemua = buatChip("Semua", null)
        chipSemua.isChecked = true
        repo.daftarDaerah().forEach { buatChip(it.nama, it.slug) }
    }

    private fun buatChip(teks: String, slug: String?): Chip {
        val chip = layoutInflater.inflate(R.layout.chip_daerah, binding.chipGroupDaerah, false) as Chip
        chip.id = View.generateViewId()
        chip.text = teks
        slugPerChip[chip.id] = slug
        binding.chipGroupDaerah.addView(chip)
        return chip
    }

    // Gabungan tiga syarat: kata kunci, kategori, dan daerah
    private fun terapkanFilter() {
        if (_binding == null) return
        val kata = binding.etCari.text.toString().trim().lowercase()
        val kategori = when (binding.chipGroupKategori.checkedChipId) {
            R.id.chipAlam -> "Alam"
            R.id.chipSejarah -> "Sejarah"
            R.id.chipBudaya -> "Budaya"
            else -> null
        }
        val slugDaerah = slugPerChip[binding.chipGroupDaerah.checkedChipId]

        val hasil = semuaDestinasi.filter { d ->
            (kategori == null || d.kategori == kategori) &&
                (slugDaerah == null || d.daerahSlug == slugDaerah) &&
                (kata.isEmpty() ||
                    d.nama.lowercase().contains(kata) ||
                    d.lokasi.lowercase().contains(kata) ||
                    d.namaDaerah.lowercase().contains(kata))
        }

        adapter.perbarui(hasil)
        binding.tvHasil.text = getString(R.string.jelajah_hasil, hasil.size)
        binding.layoutKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun sembunyikanKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etCari.windowToken, 0)
        binding.etCari.clearFocus()
    }

    override fun onDestroyView() {
        binding.rvHasil.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
