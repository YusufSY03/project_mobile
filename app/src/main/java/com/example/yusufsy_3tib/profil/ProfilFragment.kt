package com.example.yusufsy_3tib.profil

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.auth.LoginActivity
import com.example.yusufsy_3tib.databinding.FragmentProfilBinding
import com.example.yusufsy_3tib.onboarding.OnboardingActivity
import com.example.yusufsy_3tib.util.Konstanta
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfilFragment : Fragment() {
    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Data untuk Simple ListView
        val listMenuProfil = listOf(
            mapOf(
                "title" to "Pusat Bantuan",
                "desc" to getString(R.string.menu_bantuan_desc)
            ),
            mapOf(
                "title" to "Tentang Aplikasi",
                "desc" to getString(R.string.menu_tentang_desc)
            ),
            mapOf(
                "title" to "Syarat & Ketentuan",
                "desc" to "Kebijakan privasi pengguna"
            )
        )

        // Memasang SimpleAdapter sesuai modul
        val adapter = SimpleAdapter(
            requireContext(),
            listMenuProfil,
            android.R.layout.simple_list_item_2,
            arrayOf("title", "desc"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )
        binding.lvMenuProfil.adapter = adapter

        // Aksi saat item Simple ListView diklik
        binding.lvMenuProfil.setOnItemClickListener { _, _, position, _ ->
            if (position == 0) {
                // Item 0: "Pusat Bantuan" -> Membuka ulang OnboardingActivity
                val intent = Intent(requireContext(), OnboardingActivity::class.java)
                intent.putExtra(Konstanta.EXTRA_DARI_AWAL, false)
                startActivity(intent)
            } else {
                val selectedItem = listMenuProfil[position]
                Toast.makeText(
                    requireContext(),
                    "Membuka ${selectedItem["title"]}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Logika Tombol Log Out
        binding.btnLogout.setOnClickListener {
            val sharedPref = requireContext().getSharedPreferences(Konstanta.PREF_USER, Context.MODE_PRIVATE)

            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Konfirmasi Log Out")
                .setMessage(R.string.dialog_logout_msg)
                .setPositiveButton("Ya") { dialog, _ ->
                    sharedPref.edit().clear().apply()
                    dialog.dismiss()

                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Tidak") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}