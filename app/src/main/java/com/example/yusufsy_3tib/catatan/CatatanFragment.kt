package com.example.yusufsy_3tib.catatan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.local.AppDatabase
import com.example.yusufsy_3tib.data.local.entity.CatatanEntity
import com.example.yusufsy_3tib.databinding.FragmentCatatanBinding
import com.example.yusufsy_3tib.util.Sesi
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class CatatanFragment : Fragment() {
    private var _binding: FragmentCatatanBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private lateinit var adapter: CatatanAdapter
    private val daftarCatatan = mutableListOf<CatatanEntity>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatatanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getInstance(requireContext())
        adapter = CatatanAdapter(daftarCatatan) { catatan -> deleteCatatan(catatan) }

        binding.rvCatatan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCatatan.adapter = adapter

        binding.fabTambahCatatan.setOnClickListener {
            startActivity(Intent(requireContext(), CatatanFormActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) fetchCatatan()
    }

    private fun fetchCatatan() {
        viewLifecycleOwner.lifecycleScope.launch {
            val result = db.catatanDao().getAll(Sesi.userId(requireContext()))
            daftarCatatan.clear()
            daftarCatatan.addAll(result)
            adapter.notifyDataSetChanged()
            binding.layoutKosong.visibility = if (result.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun deleteCatatan(catatan: CatatanEntity) {
        viewLifecycleOwner.lifecycleScope.launch {
            db.catatanDao().delete(catatan)
            fetchCatatan()
            tampilkanSnackbarHapus(catatan)
        }
    }

    // Snackbar "Catatan dihapus" + Batal. File foto baru dihapus setelah Snackbar hilang tanpa Batal.
    private fun tampilkanSnackbarHapus(catatan: CatatanEntity) {
        val b = _binding ?: return
        val dao = db.catatanDao()
        Snackbar.make(b.root, R.string.snackbar_catatan_dihapus, Snackbar.LENGTH_LONG)
            .setAnchorView(b.fabTambahCatatan)
            .setAction(R.string.snackbar_batal) {
                // Batal: masukkan lagi dengan id yang sama agar urutan tetap.
                // Pakai scope sendiri karena fragment bisa saja sudah hancur.
                CoroutineScope(Dispatchers.IO).launch {
                    dao.insert(catatan)
                    withContext(Dispatchers.Main) {
                        if (_binding != null) fetchCatatan()
                    }
                }
            }
            .addCallback(object : Snackbar.Callback() {
                override fun onDismissed(transientBottomBar: Snackbar?, event: Int) {
                    if (event == DISMISS_EVENT_ACTION) return
                    catatan.fotoPath?.let { path ->
                        CoroutineScope(Dispatchers.IO).launch { File(path).delete() }
                    }
                }
            })
            .show()
    }

    override fun onDestroyView() {
        binding.rvCatatan.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
