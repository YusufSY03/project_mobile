package com.example.yusufsy_3tib.detail

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.remote.dto.UlasanBaru
import com.example.yusufsy_3tib.data.remote.dto.UlasanDto
import com.example.yusufsy_3tib.data.repo.UlasanRepository
import com.example.yusufsy_3tib.databinding.FragmentDetailUlasanBinding
import com.example.yusufsy_3tib.databinding.SheetTulisUlasanBinding
import com.example.yusufsy_3tib.util.Konstanta
import com.example.yusufsy_3tib.util.Sesi
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.util.Locale

class UlasanFragment : Fragment() {
    private var _binding: FragmentDetailUlasanBinding? = null
    private val binding get() = _binding!!
    private val repo = UlasanRepository()
    private lateinit var adapter: UlasanAdapter
    private var slug = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailUlasanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        slug = requireActivity().intent.getStringExtra(Konstanta.EXTRA_SLUG) ?: ""

        adapter = UlasanAdapter(
            bisaHapus = { ulasan ->
                val context = requireContext()
                Sesi.isAdmin(context) ||
                    (ulasan.penggunaId != null && ulasan.penggunaId == Sesi.userId(context))
            },
            onHapus = { konfirmasiHapus(it) }
        )
        binding.rvUlasan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUlasan.adapter = adapter

        (activity as? DetailActivity)?.tombolTulisUlasan()?.setOnClickListener { bukaFormUlasan() }
        binding.btnCobaLagiUlasan.setOnClickListener { muat() }
        muat()
    }

    private fun muat() {
        viewLifecycleOwner.lifecycleScope.launch {
            binding.pbUlasan.visibility = View.VISIBLE
            binding.rvUlasan.visibility = View.GONE
            binding.layoutKosong.visibility = View.GONE
            binding.layoutRingkasan.visibility = View.GONE

            val hasil = repo.ambil(slug)
            binding.pbUlasan.visibility = View.GONE

            if (hasil == null) {
                tampilkanPesan(getString(R.string.ulasan_gagal), tombolCobaLagi = true)
                (activity as? DetailActivity)?.perbaruiBadgeUlasan(0)
                return@launch
            }

            adapter.perbarui(hasil)
            (activity as? DetailActivity)?.perbaruiBadgeUlasan(hasil.size)

            if (hasil.isEmpty()) {
                tampilkanPesan(getString(R.string.ulasan_kosong), tombolCobaLagi = false)
            } else {
                val rata = hasil.map { it.rating }.average()
                binding.tvRataRata.text = String.format(Locale.forLanguageTag("id-ID"), "%.1f", rata)
                binding.tvJumlahUlasan.text = getString(R.string.jumlah_ulasan, hasil.size)
                binding.layoutRingkasan.visibility = View.VISIBLE
                binding.rvUlasan.visibility = View.VISIBLE
            }
        }
    }

    private fun tampilkanPesan(pesan: String, tombolCobaLagi: Boolean) {
        binding.tvKosongUlasan.text = pesan
        binding.btnCobaLagiUlasan.visibility = if (tombolCobaLagi) View.VISIBLE else View.GONE
        binding.layoutKosong.visibility = View.VISIBLE
    }

    private fun konfirmasiHapus(ulasan: UlasanDto) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Ulasan")
            .setMessage(R.string.dialog_hapus_ulasan)
            .setPositiveButton("Ya") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    if (repo.hapus(ulasan.id)) {
                        muat()
                    } else {
                        Toast.makeText(requireContext(), R.string.error_jaringan, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun bukaFormUlasan() {
        val context = requireContext()
        if (Sesi.userId(context) == 0L) {
            // Sesi lama (sebelum ada akun sungguhan): minta masuk ulang
            Toast.makeText(context, R.string.ulasan_masuk_ulang, Toast.LENGTH_LONG).show()
            return
        }

        val sheet = BottomSheetDialog(context)
        val form = SheetTulisUlasanBinding.inflate(layoutInflater)
        sheet.setContentView(form.root)
        sheet.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        sheet.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        var nilai = 0
        val bintang = listOf(
            form.imgBintang1, form.imgBintang2, form.imgBintang3, form.imgBintang4, form.imgBintang5
        )

        fun warnaiBintang() {
            bintang.forEachIndexed { indeks, gambar ->
                val warna = if (indeks < nilai) R.color.emas else R.color.abu_placeholder
                gambar.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, warna))
            }
        }
        warnaiBintang()

        bintang.forEachIndexed { indeks, gambar ->
            gambar.setOnClickListener {
                nilai = indeks + 1
                warnaiBintang()
            }
        }

        form.btnKirim.setOnClickListener {
            val komentar = form.etKomentar.text.toString().trim()
            form.tilKomentar.error = null
            if (nilai == 0) {
                Toast.makeText(context, "Pilih bintang dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (komentar.isEmpty()) {
                form.tilKomentar.error = "Isi komentar dulu"
                return@setOnClickListener
            }

            form.btnKirim.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                val berhasil = repo.kirim(
                    UlasanBaru(slug, Sesi.userId(context), Sesi.namaTampilan(context), nilai, komentar)
                )
                if (berhasil) {
                    sheet.dismiss()
                    Toast.makeText(context, "Ulasan terkirim", Toast.LENGTH_SHORT).show()
                    muat()
                } else {
                    form.btnKirim.isEnabled = true
                    Toast.makeText(context, R.string.ulasan_kirim_gagal, Toast.LENGTH_SHORT).show()
                }
            }
        }
        sheet.show()
    }

    override fun onDestroyView() {
        binding.rvUlasan.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
