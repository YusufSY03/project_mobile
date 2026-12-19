package com.example.yusufsy_3tib.splash

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.yusufsy_3tib.auth.LoginActivity
import com.example.yusufsy_3tib.databinding.ActivitySplashBinding
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.main.BaseActivity
import com.example.yusufsy_3tib.onboarding.OnboardingActivity
import com.example.yusufsy_3tib.util.Konstanta
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        lifecycleScope.launch {
            // Ambil data terbaru dari Supabase selagi layar pembuka tampil (maksimal menunggu 5 detik)
            val sinkron = async { WisataRepository(applicationContext).sinkron() }
            delay(2200)
            withTimeoutOrNull(3000) { sinkron.await() }

            val userPref = getSharedPreferences(Konstanta.PREF_USER, Context.MODE_PRIVATE)
            val isLogin = userPref.getBoolean(Konstanta.KEY_IS_LOGIN, false)

            val appPref = getSharedPreferences(Konstanta.PREF_APP, Context.MODE_PRIVATE)
            val tutorialSeen = appPref.getBoolean(Konstanta.KEY_TUTORIAL_SEEN, false)

            val intent = when {
                isLogin -> Intent(this@SplashActivity, BaseActivity::class.java)
                !tutorialSeen -> Intent(this@SplashActivity, OnboardingActivity::class.java).apply {
                    putExtra(Konstanta.EXTRA_DARI_AWAL, true)
                }
                else -> Intent(this@SplashActivity, LoginActivity::class.java)
            }

            startActivity(intent)
            finish()
        }
    }
}
