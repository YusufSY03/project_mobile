package com.example.yusufsy_3tib.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.repo.AuthRepository
import com.example.yusufsy_3tib.data.repo.HasilAuth
import com.example.yusufsy_3tib.databinding.ActivityRegisterBinding
import com.example.yusufsy_3tib.main.BaseActivity
import com.example.yusufsy_3tib.util.Sesi
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val auth = AuthRepository()
    private val polaUsername = Regex("^[a-z0-9_]{4,20}$")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        binding.btnDaftar.setOnClickListener { prosesDaftar() }
        binding.tvKeLogin.setOnClickListener { finish() }
    }

    private fun prosesDaftar() {
        val nama = binding.etNama.text.toString().trim()
        val username = binding.etUsername.text.toString().trim().lowercase()
        val password = binding.etPassword.text.toString()
        val konfirmasi = binding.etKonfirmasi.text.toString()

        binding.tilNama.error = null
        binding.tilUsername.error = null
        binding.tilPassword.error = null
        binding.tilKonfirmasi.error = null

        if (nama.isEmpty()) {
            binding.tilNama.error = getString(R.string.error_wajib_isi)
            return
        }
        if (!polaUsername.matches(username)) {
            binding.tilUsername.error = getString(R.string.error_username_format)
            return
        }
        if (password.length < 6) {
            binding.tilPassword.error = getString(R.string.error_password_pendek)
            return
        }
        if (konfirmasi != password) {
            binding.tilKonfirmasi.error = getString(R.string.error_konfirmasi)
            return
        }

        aturMemuat(true)
        lifecycleScope.launch {
            when (val hasil = auth.daftar(nama, username, password)) {
                is HasilAuth.Sukses -> {
                    // Setelah daftar langsung masuk ke aplikasi
                    Sesi.simpan(this@RegisterActivity, hasil.pengguna)
                    val intent = Intent(this@RegisterActivity, BaseActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                HasilAuth.UsernameAda -> {
                    aturMemuat(false)
                    binding.tilUsername.error = getString(R.string.error_username_ada)
                }
                HasilAuth.GagalJaringan -> {
                    aturMemuat(false)
                    tampilkanDialog(getString(R.string.error_jaringan))
                }
                is HasilAuth.GagalServer -> {
                    aturMemuat(false)
                    tampilkanDialog(getString(R.string.error_server, hasil.kode))
                }
                else -> aturMemuat(false)
            }
        }
    }

    private fun aturMemuat(memuat: Boolean) {
        binding.btnDaftar.isEnabled = !memuat
        binding.pbDaftar.visibility = if (memuat) View.VISIBLE else View.GONE
    }

    private fun tampilkanDialog(pesan: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Daftar Gagal")
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
