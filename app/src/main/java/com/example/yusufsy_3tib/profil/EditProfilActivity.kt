package com.example.yusufsy_3tib.profil

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.repo.AuthRepository
import com.example.yusufsy_3tib.data.repo.HasilUbahProfil
import com.example.yusufsy_3tib.databinding.ActivityEditProfilBinding
import com.example.yusufsy_3tib.util.FotoProfil
import com.example.yusufsy_3tib.util.Sesi
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class EditProfilActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProfilBinding
    private val auth = AuthRepository()

    // Pemilih foto bawaan sistem (tanpa izin penyimpanan)
    private val pilihFoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) simpanFoto(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditProfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Username hanya tampil, nama terisi dari sesi
        binding.tvUsernameEdit.text = "@${Sesi.username(this)}"
        if (savedInstanceState == null) {
            binding.etNama.setText(Sesi.namaTampilan(this))
        }

        muatFoto()
        binding.btnGantiFoto.setOnClickListener {
            pilihFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        binding.btnHapusFoto.setOnClickListener {
            FotoProfil.hapus(this, Sesi.userId(this))
            muatFoto()
            Snackbar.make(binding.root, R.string.foto_profil_dihapus, Snackbar.LENGTH_SHORT).show()
        }

        binding.btnSimpan.setOnClickListener { prosesSimpan() }
    }

    // Foto langsung berlaku tanpa menunggu tombol Simpan
    private fun simpanFoto(uri: Uri) {
        lifecycleScope.launch {
            val berhasil = FotoProfil.simpan(applicationContext, Sesi.userId(this@EditProfilActivity), uri)
            if (berhasil) {
                muatFoto()
                Snackbar.make(binding.root, R.string.foto_profil_diperbarui, Snackbar.LENGTH_SHORT).show()
            } else {
                Snackbar.make(binding.root, R.string.foto_profil_gagal, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    // Tampilkan foto bila ada, kalau tidak tampilkan inisial. Tombol Hapus hanya bila foto ada.
    private fun muatFoto() {
        val id = Sesi.userId(this)
        val ada = FotoProfil.ada(this, id)
        binding.tvInisialEdit.text = Sesi.namaTampilan(this).first().uppercaseChar().toString()
        binding.imgFotoEdit.visibility = if (ada) View.VISIBLE else View.GONE
        binding.tvInisialEdit.visibility = if (ada) View.INVISIBLE else View.VISIBLE
        binding.btnHapusFoto.visibility = if (ada) View.VISIBLE else View.GONE
        if (ada) FotoProfil.tampilkan(this, id, binding.imgFotoEdit)
    }

    private fun prosesSimpan() {
        val nama = binding.etNama.text.toString().trim()
        val passLama = binding.etPasswordLama.text.toString()
        val passBaru = binding.etPasswordBaru.text.toString()
        val konfirmasi = binding.etKonfirmasi.text.toString()

        binding.tilNama.error = null
        binding.tilPasswordLama.error = null
        binding.tilPasswordBaru.error = null
        binding.tilKonfirmasi.error = null

        if (nama.isEmpty()) {
            binding.tilNama.error = getString(R.string.error_wajib_isi)
            return
        }

        // Bagian password opsional: kosong semua = hanya ganti nama
        val gantiPassword = passLama.isNotEmpty() || passBaru.isNotEmpty() || konfirmasi.isNotEmpty()
        if (gantiPassword) {
            if (passLama.isEmpty()) {
                binding.tilPasswordLama.error = getString(R.string.error_wajib_isi)
                return
            }
            if (passBaru.length < 6) {
                binding.tilPasswordBaru.error = getString(R.string.error_password_pendek)
                return
            }
            if (passBaru == passLama) {
                binding.tilPasswordBaru.error = getString(R.string.edit_profil_pass_sama)
                return
            }
            if (konfirmasi != passBaru) {
                binding.tilKonfirmasi.error = getString(R.string.error_konfirmasi)
                return
            }
        }

        val namaBerubah = nama != Sesi.namaTampilan(this)
        if (!namaBerubah && !gantiPassword) {
            Snackbar.make(binding.root, R.string.edit_profil_tanpa_perubahan, Snackbar.LENGTH_SHORT).show()
            return
        }

        aturMemuat(true)
        lifecycleScope.launch {
            val hasil = auth.ubahProfil(
                userId = Sesi.userId(this@EditProfilActivity),
                username = Sesi.username(this@EditProfilActivity),
                namaBaru = if (namaBerubah) nama else null,
                passwordLama = if (gantiPassword) passLama else null,
                passwordBaru = if (gantiPassword) passBaru else null
            )
            when (hasil) {
                HasilUbahProfil.Sukses -> {
                    if (namaBerubah) Sesi.perbaruiNama(this@EditProfilActivity, nama)
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                HasilUbahProfil.PasswordLamaSalah -> {
                    aturMemuat(false)
                    binding.tilPasswordLama.error = getString(R.string.edit_profil_pass_lama_salah)
                }
                HasilUbahProfil.GagalJaringan -> {
                    aturMemuat(false)
                    Snackbar.make(binding.root, R.string.error_jaringan, Snackbar.LENGTH_LONG).show()
                }
                is HasilUbahProfil.GagalServer -> {
                    aturMemuat(false)
                    Snackbar.make(
                        binding.root, getString(R.string.error_server, hasil.kode), Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun aturMemuat(memuat: Boolean) {
        binding.btnSimpan.isEnabled = !memuat
        binding.pbSimpan.visibility = if (memuat) View.VISIBLE else View.GONE
    }
}
