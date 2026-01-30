package com.example.tugas_projekbp3

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import java.util.*

class dashboard : AppCompatActivity() {

    private lateinit var tvHeaderName: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        // 1. Inisialisasi View (Pastikan ID tvHeaderName ada di XML Dashboard lu)
        tvHeaderName = findViewById(R.id.tvHeaderName)

        val cardBuat = findViewById<MaterialCardView>(R.id.cardBuatJadwal)
        val cardLihat = findViewById<MaterialCardView>(R.id.cardLihatJadwal)
        val cardStatistik = findViewById<MaterialCardView>(R.id.cardStatistik)
        val cardAkun = findViewById<MaterialCardView>(R.id.cardAkun)

        // 2. Logika Navigasi Ke Halaman Lain
        cardBuat.setOnClickListener {
            startActivity(Intent(this, buat_jadwal::class.java))
        }

        cardLihat.setOnClickListener {
            startActivity(Intent(this, liat_jadwal::class.java))
        }

        cardStatistik.setOnClickListener {
            startActivity(Intent(this, statistik::class.java))
        }

        cardAkun.setOnClickListener {
            startActivity(Intent(this, profile::class.java))
        }

        // 3. Tambahkan Efek Animasi Klik
        setupTouchAnimation(cardBuat)
        setupTouchAnimation(cardLihat)
        setupTouchAnimation(cardStatistik)
        setupTouchAnimation(cardAkun)
    }

    // ONRESUME: Ini yang bikin nama jadi REALTIME tiap kali layar dibuka
    override fun onResume() {
        super.onResume()
        updateSapaanUser()
    }

    private fun updateSapaanUser() {
        // Mengambil data dari kantong SharedPreferences yang diisi di Login/Google
        val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)

        // Ambil nama berdasarkan key "USER_NAME"
        val namaUser = sharedPref.getString("USER_NAME", "User")

        // Logika Sapaan Berdasarkan Jam
        val jam = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val sapaan = when (jam) {
            in 4..10 -> "Selamat Pagi"
            in 11..14 -> "Selamat Siang"
            in 15..17 -> "Selamat Sore"
            else -> "Selamat Malam"
        }

        // Tampilkan ke layar (Contoh: Selamat Pagi, Muhammad Danil Jamaludin)
        tvHeaderName.text = "$sapaan,\n$namaUser"
    }

    // Fungsi Animasi agar konsisten dengan halaman Login
    private fun setupTouchAnimation(view: MaterialCardView) {
        view.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                }
            }
            false
        }
    }
}