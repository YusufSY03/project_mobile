package com.example.yusufsy_3tib.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.repo.AuthRepository
import com.example.yusufsy_3tib.data.repo.HasilAuth
import com.example.yusufsy_3tib.databinding.ActivityLoginBinding
import com.example.yusufsy_3tib.main.BaseActivity
import com.example.yusufsy_3tib.util.Sesi
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val auth = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        binding.btnLogin.setOnClickListener { prosesLogin() }
        binding.tvKeDaftar.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun prosesLogin() {
        val username = binding.etUsername.text.toString().trim().lowercase()
        val password = binding.etPassword.text.toString()

        binding.tilUsername.error = null
        binding.tilPassword.error = null
        if (username.isEmpty()) {
            binding.tilUsername.error = getString(R.string.error_wajib_isi)
            return
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = getString(R.string.error_wajib_isi)
            return
        }

        aturMemuat(true)
        lifecycleScope.launch {
            when (val hasil = auth.login(username, password)) {
                is HasilAuth.Sukses -> {
                    Sesi.simpan(this@LoginActivity, hasil.pengguna)
                    val intent = Intent(this@LoginActivity, BaseActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                HasilAuth.GagalKredensial -> {
                    aturMemuat(false)
                    tampilkanDialog(getString(R.string.login_gagal_pesan))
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
        binding.btnLogin.isEnabled = !memuat
        binding.pbLogin.visibility = if (memuat) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun tampilkanDialog(pesan: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Login Gagal")
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
