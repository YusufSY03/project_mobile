package com.example.yusufsy_3tib.beranda

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.yusufsy_3tib.daerah.DaerahActivity
import com.example.yusufsy_3tib.databinding.FragmentBerandaBinding
import com.example.yusufsy_3tib.terdekat.TerdekatActivity
import com.example.yusufsy_3tib.util.Konstanta

class BerandaFragment : Fragment() {
    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Menampilkan sapaan user dari SharedPreferences
        val defaultUser = "Pengguna"
        val sharedPref = requireContext().getSharedPreferences(Konstanta.PREF_USER, Context.MODE_PRIVATE)
        val username = sharedPref.getString(Konstanta.KEY_USERNAME, defaultUser) ?: defaultUser
        binding.tvSapaan.text = "Halo, $username!"

        // Navigasi klik kartu daerah ke DaerahActivity
        binding.cardBukittinggi.setOnClickListener {
            val intent = Intent(requireContext(), DaerahActivity::class.java)
            intent.putExtra(Konstanta.EXTRA_NAMA_DAERAH, "Bukittinggi")
            startActivity(intent)
        }

        binding.cardLimaPuluh.setOnClickListener {
            val intent = Intent(requireContext(), DaerahActivity::class.java)
            intent.putExtra(Konstanta.EXTRA_NAMA_DAERAH, "Kab. Lima Puluh Kota")
            startActivity(intent)
        }

        binding.cardTanahDatar.setOnClickListener {
            val intent = Intent(requireContext(), DaerahActivity::class.java)
            intent.putExtra(Konstanta.EXTRA_NAMA_DAERAH, "Kab. Tanah Datar")
            startActivity(intent)
        }

        binding.cardPesisirSelatan.setOnClickListener {
            val intent = Intent(requireContext(), DaerahActivity::class.java)
            intent.putExtra(Konstanta.EXTRA_NAMA_DAERAH, "Kab. Pesisir Selatan")
            startActivity(intent)
        }

        binding.cardTerdekat.setOnClickListener {
            startActivity(Intent(requireContext(), TerdekatActivity::class.java))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}