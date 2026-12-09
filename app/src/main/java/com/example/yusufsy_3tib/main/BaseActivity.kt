package com.example.yusufsy_3tib.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.beranda.BerandaFragment
import com.example.yusufsy_3tib.catatan.CatatanFragment
import com.example.yusufsy_3tib.databinding.ActivityBaseBinding
import com.example.yusufsy_3tib.profil.ProfilFragment
import com.example.yusufsy_3tib.wishlist.WishlistFragment

class BaseActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // Fragment default saat pertama kali dibuka
        replaceFragment(BerandaFragment())

        // Logika perpindahan tab menggunakan fragment proyekmu
        binding.bottomNavView.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_beranda -> {
                    replaceFragment(BerandaFragment())
                    true
                }
                R.id.nav_wishlist -> {
                    replaceFragment(WishlistFragment())
                    true
                }
                R.id.nav_profil -> {
                    replaceFragment(ProfilFragment())
                    true
                }
                R.id.nav_catatan -> {
                    replaceFragment(CatatanFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }
}