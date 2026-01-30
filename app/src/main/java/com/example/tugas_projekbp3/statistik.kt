package com.example.tugas_projekbp3

import android.content.Context
import android.os.Bundle
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class statistik : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistik)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        // Ini kuncinya! Tiap kali user balik dari edit/hapus,
        // angka langsung dihitung ulang dari SharedPreferences terbaru.
        hitungDataRealtime()
    }

    private fun hitungDataRealtime() {
        val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)

        // Mengambil daftar tugas aktif (termasuk yang baru di-edit)
        val setTugas = sharedPref.getStringSet("DAFTAR_TUGAS_SET", mutableSetOf())
        val jumlahAktif = setTugas?.size ?: 0

        // Mengambil jumlah yang sudah diklik "Selesai" (checkbox)
        val tugasSelesai = sharedPref.getInt("TUGAS_SELESAI", 0)

        val totalTugas = jumlahAktif + tugasSelesai

        val persentase = if (totalTugas > 0) {
            ((tugasSelesai.toDouble() / totalTugas.toDouble()) * 100).toInt()
        } else { 0 }

        // Update UI secara Realtime
        findViewById<TextView>(R.id.tvTotalTugas).text = "Total Tugas: $totalTugas"
        findViewById<TextView>(R.id.tvTugasSelesai).text = "Selesai: $tugasSelesai"
        findViewById<TextView>(R.id.tvTugasSisa).text = "Sisa: $jumlahAktif"

        // Animasi progress bar akan mengikuti persentase terbaru
        findViewById<ProgressBar>(R.id.progressCircle).progress = persentase
        findViewById<TextView>(R.id.tvPercentage).text = "$persentase%"

        findViewById<TextView>(R.id.tvStatusKeterangan).text = when {
            totalTugas == 0 -> "Belum ada tugas."
            persentase == 100 -> "Hebat! Semua beres!"
            persentase >= 50 -> "Bagus, setengah jalan lagi!"
            else -> "Ayo mulai cicil tugasmu!"
        }
    }
}