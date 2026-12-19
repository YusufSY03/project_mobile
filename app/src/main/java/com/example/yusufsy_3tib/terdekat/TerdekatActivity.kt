package com.example.yusufsy_3tib.terdekat

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yusufsy_3tib.R
import com.example.yusufsy_3tib.data.model.DestinasiJarak
import com.example.yusufsy_3tib.data.repo.WisataRepository
import com.example.yusufsy_3tib.databinding.ActivityTerdekatBinding
import com.example.yusufsy_3tib.util.JarakUtil
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch

class TerdekatActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTerdekatBinding
    private lateinit var lokasiClient: FusedLocationProviderClient
    private lateinit var adapter: TerdekatAdapter
    private lateinit var repo: WisataRepository
    private val daftarHasil = mutableListOf<DestinasiJarak>()
    private var penanda: CancellationTokenSource? = null
    private var bukaPengaturan = false

    private val izinLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { hasil ->
        val diizinkan = hasil[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                hasil[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (diizinkan) {
            ambilLokasi()
        } else {
            // Kalau sistem tidak mau menampilkan dialog lagi, arahkan ke Pengaturan
            bukaPengaturan =
                !shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)
            tampilkanIzinDitolak()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTerdekatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.title = "Destinasi Terdekat"
        binding.toolbar.setNavigationOnClickListener { finish() }

        repo = WisataRepository(applicationContext)
        lokasiClient = LocationServices.getFusedLocationProviderClient(this)
        adapter = TerdekatAdapter(daftarHasil)
        binding.rvTerdekat.layoutManager = LinearLayoutManager(this)
        binding.rvTerdekat.adapter = adapter

        binding.btnSegarkan.setOnClickListener { mulaiCari() }
        binding.btnAksi.setOnClickListener {
            if (bukaPengaturan) {
                startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", packageName, null)
                    )
                )
            } else {
                mulaiCari()
            }
        }

        mulaiCari()
    }

    override fun onResume() {
        super.onResume()
        // Kembali dari Pengaturan: cari ulang kalau izin sudah diberikan
        if (bukaPengaturan && sudahAdaIzin()) {
            bukaPengaturan = false
            ambilLokasi()
        }
    }

    override fun onDestroy() {
        penanda?.cancel()
        super.onDestroy()
    }

    private fun sudahAdaIzin(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun mulaiCari() {
        if (sudahAdaIzin()) {
            ambilLokasi()
        } else {
            izinLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun ambilLokasi() {
        tampilkanMemuat()
        penanda?.cancel()
        val tokenBaru = CancellationTokenSource()
        penanda = tokenBaru

        lokasiClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY, tokenBaru.token
        ).addOnSuccessListener { lokasi ->
            if (isFinishing || isDestroyed) return@addOnSuccessListener
            if (lokasi != null) {
                urutkanDestinasi(lokasi.latitude, lokasi.longitude)
            } else {
                // Cadangan: pakai lokasi terakhir yang tersimpan
                lokasiClient.lastLocation.addOnSuccessListener { terakhir ->
                    if (isFinishing || isDestroyed) return@addOnSuccessListener
                    if (terakhir != null) {
                        urutkanDestinasi(terakhir.latitude, terakhir.longitude)
                    } else {
                        tampilkanGagal()
                    }
                }.addOnFailureListener {
                    if (isFinishing || isDestroyed) return@addOnFailureListener
                    tampilkanGagal()
                }
            }
        }.addOnFailureListener {
            if (isFinishing || isDestroyed) return@addOnFailureListener
            tampilkanGagal()
        }
    }

    // Hitung jarak ke tiap destinasi lalu urutkan dari yang terdekat
    private fun urutkanDestinasi(latSaya: Double, lonSaya: Double) {
        lifecycleScope.launch {
            var semua = repo.daftarDestinasi()
            if (semua.isEmpty()) {
                // Cache masih kosong: coba ambil dari server sekali
                repo.sinkron()
                semua = repo.daftarDestinasi()
            }
            if (semua.isEmpty()) {
                tampilkanDataKosong()
                return@launch
            }

            val hasil = semua.map { destinasi ->
                DestinasiJarak(
                    destinasi,
                    JarakUtil.hitungMeter(latSaya, lonSaya, destinasi.latitude, destinasi.longitude)
                )
            }.sortedBy { it.jarakMeter }

            daftarHasil.clear()
            daftarHasil.addAll(hasil)
            adapter.notifyDataSetChanged()
            tampilkanHasil()
        }
    }

    private fun tampilkanMemuat() {
        binding.rvTerdekat.visibility = View.GONE
        binding.layoutStatus.visibility = View.VISIBLE
        binding.imgStatus.visibility = View.GONE
        binding.progressBar.visibility = View.VISIBLE
        binding.tvStatus.text = "Mencari lokasimu"
        binding.btnAksi.visibility = View.GONE
    }

    private fun tampilkanIzinDitolak() {
        tampilkanStatus(getString(R.string.terdekat_izin_ditolak))
        binding.btnAksi.text = if (bukaPengaturan) "Buka Pengaturan" else "Izinkan"
    }

    private fun tampilkanGagal() {
        tampilkanStatus(getString(R.string.terdekat_lokasi_gagal))
        binding.btnAksi.text = "Coba Lagi"
    }

    private fun tampilkanDataKosong() {
        tampilkanStatus(getString(R.string.terdekat_data_kosong))
        binding.btnAksi.text = "Coba Lagi"
    }

    // Keadaan pesan: ikon, teks, dan tombol aksi
    private fun tampilkanStatus(pesan: String) {
        binding.rvTerdekat.visibility = View.GONE
        binding.layoutStatus.visibility = View.VISIBLE
        binding.progressBar.visibility = View.GONE
        binding.imgStatus.visibility = View.VISIBLE
        binding.tvStatus.text = pesan
        binding.btnAksi.visibility = View.VISIBLE
    }

    private fun tampilkanHasil() {
        binding.layoutStatus.visibility = View.GONE
        binding.rvTerdekat.visibility = View.VISIBLE
    }
}
