package com.example.yusufsy_3tib.beranda

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.daerah.DaerahActivity
import com.example.yusufsy_3tib.data.model.Daerah
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.FragmentBerandaBinding
import com.example.yusufsy_3tib.terdekat.TerdekatActivity
import com.example.yusufsy_3tib.util.Konstanta
import com.example.yusufsy_3tib.util.Sapaan
import com.example.yusufsy_3tib.util.Sesi
import kotlinx.coroutines.launch

class BerandaFragment : Fragment() {
    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!
    private lateinit var repo: WisataRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = WisataRepository(requireContext().applicationContext)

        binding.tvSalam.text = "${Sapaan.waktu()},"
        binding.tvNama.text = Sesi.namaTampilan(requireContext())

        binding.rvDaerah.layoutManager = GridLayoutManager(requireContext(), 2)

        binding.cardTerdekat.setOnClickListener {
            startActivity(Intent(requireContext(), TerdekatActivity::class.java))
        }
        binding.btnCobaLagi.setOnClickListener { muatData(sinkronDulu = true) }

        muatData(sinkronDulu = false)
    }

    private fun muatData(sinkronDulu: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            tampilkanMemuat()
            if (sinkronDulu) repo.sinkron()

            var daftar = repo.daftarDaerah()
            if (daftar.isEmpty() && !sinkronDulu) {
                // Cache masih kosong (pembukaan pertama): coba ambil dari server
                repo.sinkron()
                daftar = repo.daftarDaerah()
            }

            if (daftar.isEmpty()) tampilkanKosong() else tampilkanDaftar(daftar)
        }
    }

    private fun tampilkanMemuat() {
        binding.rvDaerah.visibility = View.GONE
        binding.layoutKosong.visibility = View.GONE
        binding.layoutMemuat.visibility = View.VISIBLE
    }

    private fun tampilkanKosong() {
        binding.layoutMemuat.visibility = View.GONE
        binding.rvDaerah.visibility = View.GONE
        binding.layoutKosong.visibility = View.VISIBLE
    }

    private fun tampilkanDaftar(daftar: List<Daerah>) {
        binding.layoutMemuat.visibility = View.GONE
        binding.layoutKosong.visibility = View.GONE
        binding.rvDaerah.adapter = DaerahAdapter(daftar) { daerah ->
            val intent = Intent(requireContext(), DaerahActivity::class.java)
            intent.putExtra(Konstanta.EXTRA_SLUG_DAERAH, daerah.slug)
            startActivity(intent)
        }
        binding.rvDaerah.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
