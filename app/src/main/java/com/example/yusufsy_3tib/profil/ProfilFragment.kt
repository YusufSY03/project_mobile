package com.example.yusufsy_3tib.profil

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.admin.AdminActivity
import com.example.yusufsy_3tib.auth.LoginActivity
import com.example.yusufsy_3tib.data.local.AppDatabase
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.FragmentProfilBinding
import com.example.yusufsy_3tib.databinding.ItemMenuProfilBinding
import com.example.yusufsy_3tib.onboarding.OnboardingActivity
import com.example.yusufsy_3tib.util.FotoProfil
import com.example.yusufsy_3tib.util.Konstanta
import com.example.yusufsy_3tib.util.Sesi
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class ProfilFragment : Fragment() {
    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    // Hasil dari halaman Edit Profil: bila berhasil, muat ulang kartu akun
    private val editProfil = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { hasil ->
        if (hasil.resultCode == Activity.RESULT_OK && _binding != null) {
            muatKartuAkun()
            tampilkanSnackbar(R.string.edit_profil_sukses)
        }
    }

    // Pemilih foto bawaan sistem (tanpa izin penyimpanan) untuk foto profil
    private val pilihFotoProfil = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && _binding != null) simpanFotoProfil(uri)
    }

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

        muatKartuAkun()
        binding.flFotoProfil.setOnClickListener {
            pilihFotoProfil.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        // Menu
        tambahBaris(R.drawable.ic_profil, getString(R.string.menu_edit_profil), getString(R.string.menu_edit_profil_desc)) {
            editProfil.launch(Intent(context, EditProfilActivity::class.java))
        }
        if (Sesi.isAdmin(context)) {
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

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            muatKartuAkun()
            muatStatistik()
        }
    }

    private fun simpanFotoProfil(uri: Uri) {
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            val berhasil = FotoProfil.simpan(appContext, Sesi.userId(appContext), uri)
            if (_binding == null) return@launch
            if (berhasil) {
                muatKartuAkun()
                tampilkanSnackbar(R.string.foto_profil_diperbarui)
            } else {
                tampilkanSnackbar(R.string.foto_profil_gagal)
            }
        }
    }

    // Kartu akun: inisial, nama, username, dan lencana peran
    private fun muatKartuAkun() {
        val context = requireContext()
        val nama = Sesi.namaTampilan(context)
        binding.tvInisial.text = nama.first().uppercaseChar().toString()
        // Foto profil (bila ada) menggantikan inisial
        val idPengguna = Sesi.userId(context)
        if (FotoProfil.ada(context, idPengguna)) {
            binding.imgFotoProfil.visibility = View.VISIBLE
            binding.tvInisial.visibility = View.INVISIBLE
            FotoProfil.tampilkan(context, idPengguna, binding.imgFotoProfil)
        } else {
            binding.imgFotoProfil.visibility = View.GONE
            binding.tvInisial.visibility = View.VISIBLE
        }
        binding.tvNamaProfil.text = nama
        binding.tvUsername.text = "@${Sesi.username(context)}"
        val admin = Sesi.isAdmin(context)
        binding.tvPeran.text = if (admin) "Admin" else "Pengguna"
        binding.tvPeran.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(context, if (admin) R.color.emas_muda else R.color.hijau_muda)
        )
    }

    // Statistik dari Room (tanpa internet).
    // Pengguna biasa: Wishlist dan Catatan saja. Admin: Destinasi dan Daerah saja.
    private fun muatStatistik() {
        val appContext = requireContext().applicationContext
        val admin = Sesi.isAdmin(appContext)
        val idPengguna = Sesi.userId(appContext)
        binding.cardStatWishlist.visibility = if (admin) View.GONE else View.VISIBLE
        binding.cardStatCatatan.visibility = if (admin) View.GONE else View.VISIBLE
        binding.cardStatDestinasi.visibility = if (admin) View.VISIBLE else View.GONE
        binding.cardStatDaerah.visibility = if (admin) View.VISIBLE else View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            val db = AppDatabase.getInstance(appContext)
            var jumlahWishlist = 0
            var jumlahCatatan = 0
            var jumlahDestinasi = 0
            var jumlahDaerah = 0
            if (admin) {
                val wisata = WisataRepository(appContext)
                jumlahDestinasi = wisata.daftarDestinasi().size
                jumlahDaerah = wisata.daftarDaerah().size
            } else {
                jumlahWishlist = db.bookmarkDao().getAllSlug(idPengguna).size
                jumlahCatatan = db.catatanDao().getAll(idPengguna).size
            }
            // Fragment bisa saja sudah hancur selama menunggu Room
            val b = _binding ?: return@launch
            b.tvJumlahWishlist.text = jumlahWishlist.toString()
            b.tvJumlahCatatan.text = jumlahCatatan.toString()
            b.tvJumlahDestinasi.text = jumlahDestinasi.toString()
            b.tvJumlahDaerah.text = jumlahDaerah.toString()
        }
    }

    // Snackbar di atas bottom navigation supaya tidak tertutup
    private fun tampilkanSnackbar(pesan: Int) {
        val snackbar = Snackbar.make(binding.root, pesan, Snackbar.LENGTH_SHORT)
        activity?.findViewById<View>(R.id.bottomNavView)?.let { snackbar.anchorView = it }
        snackbar.show()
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
