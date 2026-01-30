package com.example.tugas_projekbp3

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class popup_succes_jadwal : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            // 1. Panggil Layout XML Popup lu
            setContentView(R.layout.activity_popup_succes_jadwal)

            // 2. Ambil data tenggat dari Intent (kiriman dari buat_jadwal)
            val tglTenggat = intent.getStringExtra("TENGGAT_WAKTU") ?: "-"

            // 3. Inisialisasi View sesuai ID di XML lu
            val tvDeadline = findViewById<TextView>(R.id.tvTglTenggatPopup)
            val btnKembaliMenu = findViewById<MaterialCardView>(R.id.btnKembaliMenu)
            val btnLihatJadwal = findViewById<MaterialCardView>(R.id.btnLihatJadwal)

            // 4. Tampilkan tanggal tenggatnya
            tvDeadline.text = "Tenggat: $tglTenggat"

            // 5. Klik: Kembali ke Dashboard
            btnKembaliMenu.setOnClickListener {
                val intent = Intent(this, dashboard::class.java)
                // Clear history agar tidak menumpuk
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }

            // 6. Klik: Ke Halaman Lihat Jadwal
            btnLihatJadwal.setOnClickListener {
                val intent = Intent(this, liat_jadwal::class.java)
                startActivity(intent)
                finish()
            }

        } catch (e: Exception) {
            // Jika ada ID yang salah di XML atau error lain, ini akan muncul di Logcat
            Log.e("POPUP_ERROR", "Gagal load popup: ${e.message}")
            Toast.makeText(this, "Error Popup: ${e.message}", Toast.LENGTH_LONG).show()

            // Jika crash, langsung lempar ke Dashboard agar aplikasi tidak Force Close
            startActivity(Intent(this, dashboard::class.java))
            finish()
        }
    }
}