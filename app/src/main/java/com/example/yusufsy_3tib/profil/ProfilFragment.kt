package com.example.yusufsy_3tib.profil

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.admin.AdminActivity
import com.example.yusufsy_3tib.auth.LoginActivity
import com.example.yusufsy_3tib.databinding.FragmentProfilBinding
import com.example.yusufsy_3tib.databinding.ItemMenuProfilBinding
import com.example.yusufsy_3tib.onboarding.OnboardingActivity
import com.example.yusufsy_3tib.util.Konstanta
import com.example.yusufsy_3tib.util.Sesi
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
        val context = requireContext()

        // Kartu akun: inisial, nama, username, dan lencana peran
        val nama = Sesi.namaTampilan(context)
        binding.tvInisial.text = nama.first().uppercaseChar().toString()
        binding.tvNamaProfil.text = nama
        binding.tvUsername.text = "@${Sesi.username(context)}"
        val admin = Sesi.isAdmin(context)
        binding.tvPeran.text = if (admin) "Admin" else "Pengguna"
        binding.tvPeran.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(context, if (admin) R.color.emas_muda else R.color.hijau_muda)
        )

        // Menu
        if (admin) {
            tambahBaris(R.drawable.ic_edit, "Kelola Data", getString(R.string.menu_kelola_desc)) {
                startActivity(Intent(context, AdminActivity::class.java))
            }
        }
        tambahBaris(R.drawable.ic_bantuan, "Pusat Bantuan", getString(R.string.menu_bantuan_desc)) {
            val intent = Intent(context, OnboardingActivity::class.java)
            intent.putExtra(Konstanta.EXTRA_DARI_AWAL, false)
            startActivity(intent)
        }
        tambahBaris(R.drawable.ic_info, "Tentang Aplikasi", getString(R.string.menu_tentang_desc)) {
            tampilkanTentang()
        }
        tambahBaris(R.drawable.ic_foto, "Kredit Foto", getString(R.string.menu_kredit_desc)) {
            startActivity(Intent(context, KreditFotoActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(context)
                .setTitle("Konfirmasi Log Out")
                .setMessage(R.string.dialog_logout_msg)
                .setPositiveButton("Ya") { dialog, _ ->
                    Sesi.keluar(context)
                    dialog.dismiss()
                    val intent = Intent(context, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Tidak") { dialog, _ -> dialog.dismiss() }
                .show()
        }

    }

    // Menambah satu baris menu ke dalam kartu menu
    private fun tambahBaris(ikon: Int, judul: String, deskripsi: String, onKlik: () -> Unit) {
        val baris = ItemMenuProfilBinding.inflate(layoutInflater, binding.layoutMenu, false)
        baris.imgIkon.setImageResource(ikon)
        baris.tvJudul.text = judul
        baris.tvDesc.text = deskripsi
        baris.root.setOnClickListener { onKlik() }
        binding.layoutMenu.addView(baris.root)
    }

    private fun tampilkanTentang() {
        val context = requireContext()
        val versi = try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
        } catch (e: Exception) {
            "1.0"
        }
        MaterialAlertDialogBuilder(context)
            .setTitle(R.string.app_name)
            .setMessage(getString(R.string.tentang_pesan, versi))
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
