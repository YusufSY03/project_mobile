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
import com.example.yusufsy_3tib.jelajah.JelajahFragment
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

        // Fragment awal hanya dipasang saat pertama kali dibuka (bukan saat layar diputar)
        if (savedInstanceState == null) {
            tampilkan(BerandaFragment())
        }

        binding.bottomNavView.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_beranda -> BerandaFragment()
                R.id.nav_jelajah -> JelajahFragment()
                R.id.nav_wishlist -> WishlistFragment()
                R.id.nav_catatan -> CatatanFragment()
                R.id.nav_profil -> ProfilFragment()
                else -> null
            }
            if (fragment != null) {
                tampilkan(fragment)
                true
            } else {
                false
            }
        }

        // Menekan tab yang sedang aktif tidak memuat ulang halaman
        binding.bottomNavView.setOnItemReselectedListener { }
    }

    private fun tampilkan(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }
}
