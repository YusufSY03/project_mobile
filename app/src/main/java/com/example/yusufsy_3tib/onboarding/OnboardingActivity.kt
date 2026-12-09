package com.example.yusufsy_3tib.onboarding

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.yusufsy_3tib.auth.LoginActivity
import com.example.yusufsy_3tib.databinding.ActivityOnboardingBinding
import com.example.yusufsy_3tib.util.Konstanta

class OnboardingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Daftar fragment onboarding yang akan ditampilkan
        val fragments = listOf(
            Onboarding1Fragment(),
            Onboarding2Fragment(),
            Onboarding3Fragment()
        )

        val adapter = OnboardingAdapter(this, fragments)
        binding.viewPager.adapter = adapter
        binding.dotIndicator.attachTo(binding.viewPager)
    }

    // Fungsi publik untuk menyelesaikan tutorial
    fun selesaiTutorial() {
        // Simpan status sudah melihat tutorial di SharedPreferences "app_pref" (terpisah dari user_pref)
        val appPref = getSharedPreferences(Konstanta.PREF_APP, Context.MODE_PRIVATE)
        appPref.edit().putBoolean(Konstanta.KEY_TUTORIAL_SEEN, true).apply()

        val dariAwal = intent.getBooleanExtra(Konstanta.EXTRA_DARI_AWAL, true)
        if (dariAwal) {
            // Jika pertama kali install/buka, lanjutkan ke halaman Login
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
        // Jika dibuka ulang dari menu Pusat Bantuan (Profil), cukup tutup halaman ini
        finish()
    }
}