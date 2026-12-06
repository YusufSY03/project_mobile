package com.example.yusufsy_3tib.viral

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.api.RetrofitClient
import com.example.yusufsy_3tib.data.model.DestinasiViral
import com.example.yusufsy_3tib.databinding.FragmentViralBinding
import kotlinx.coroutines.launch

class ViralFragment : Fragment() {

    private var _binding: FragmentViralBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ViralAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentViralBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ViralAdapter(
            onEdit = { destinasi -> openForm(destinasi) },
            onDelete = { destinasi -> confirmDelete(destinasi) },
            onItemClick = { destinasi -> openUlasan(destinasi) }
        )
        binding.rvViral.layoutManager = LinearLayoutManager(requireContext())
        binding.rvViral.adapter = adapter

        binding.fabAddViral.setOnClickListener { openForm() }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadDestinasi()
    }

    private fun openForm(destinasi: DestinasiViral? = null) {
        val intent = Intent(requireContext(), ViralFormActivity::class.java)
        if (destinasi != null) {
            intent.putExtra("id", destinasi.id)
            intent.putExtra("nama", destinasi.nama)
            intent.putExtra("lokasi", destinasi.lokasi)
            intent.putExtra("kategori", destinasi.kategori)
            intent.putExtra("deskripsi", destinasi.deskripsi)
        }
        startActivity(intent)
    }

    private fun openUlasan(destinasi: DestinasiViral) {
        val intent = Intent(requireContext(), UlasanViralActivity::class.java)
        intent.putExtra("nama_destinasi", destinasi.nama)
        startActivity(intent)
    }

    private fun loadDestinasi() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val daftar = RetrofitClient.service.getDestinasi(
                    RetrofitClient.API_KEY
                )
                if (_binding == null) return@launch
                adapter.updateDestinasi(daftar)
                binding.tvEmpty.isVisible = daftar.isEmpty()
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.toast_gagal_muat_viral),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun confirmDelete(destinasi: DestinasiViral) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.dialog_hapus_viral_judul))
            .setMessage(getString(R.string.dialog_hapus_viral_pesan, destinasi.nama))
            .setNegativeButton(getString(R.string.btn_batal), null)
            .setPositiveButton(getString(R.string.btn_hapus_viral)) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.deleteDestinasi(
                            RetrofitClient.API_KEY, "eq.${destinasi.id}"
                        )
                        if (_binding == null) return@launch
                        if (response.isSuccessful) loadDestinasi()
                        else Toast.makeText(
                            requireContext(),
                            getString(R.string.toast_gagal_kode, response.code()),
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        if (_binding != null) {
                            Toast.makeText(
                                requireContext(),
                                getString(R.string.toast_koneksi_gagal),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }.show()
    }

    override fun onDestroyView() {
        binding.rvViral.adapter = null
        _binding = null
        super.onDestroyView()
    }
}

