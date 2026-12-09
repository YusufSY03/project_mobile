package com.example.yusufsy_3tib.splash

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.auth.LoginActivity
import com.example.yusufsy_3tib.main.BaseActivity
import com.example.yusufsy_3tib.onboarding.OnboardingActivity
import com.example.yusufsy_3tib.util.Konstanta
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- Logika Splash Screen 3 Kondisi (Modul Tahap 3 + Onboarding) ---
        lifecycleScope.launch {
            delay(2000) // Tahan layar splash 2 detik

            // 1. Cek status login dari SharedPreferences user_pref
            val userPref = getSharedPreferences(Konstanta.PREF_USER, Context.MODE_PRIVATE)
            val isLogin = userPref.getBoolean(Konstanta.KEY_IS_LOGIN, false)

            // 2. Cek status tutorial dari SharedPreferences app_pref
            val appPref = getSharedPreferences(Konstanta.PREF_APP, Context.MODE_PRIVATE)
            val tutorialSeen = appPref.getBoolean(Konstanta.KEY_TUTORIAL_SEEN, false)

            // 3. Tentukan halaman tujuan berdasarkan kondisi
            val intent = when {
                isLogin -> {
                    // Jika sudah login, langsung ke halaman utama BaseActivity
                    Intent(this@SplashActivity, BaseActivity::class.java)
                }
                !tutorialSeen -> {
                    // Jika belum login dan belum pernah lihat tutorial, buka OnboardingActivity dari awal
                    Intent(this@SplashActivity, OnboardingActivity::class.java).apply {
                        putExtra(Konstanta.EXTRA_DARI_AWAL, true)
                    }
                }
                else -> {
                    // Jika sudah pernah melihat tutorial tapi belum login, langsung ke LoginActivity
                    Intent(this@SplashActivity, LoginActivity::class.java)
                }
            }

            startActivity(intent)
            finish()
        }
    }
}