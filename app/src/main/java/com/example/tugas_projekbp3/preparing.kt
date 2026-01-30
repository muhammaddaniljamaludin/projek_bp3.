package com.example.tugas_projekbp3

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class preparing : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preparing)

        Handler(Looper.getMainLooper()).postDelayed({
            try {
                val intent = Intent(this, dashboard::class.java)
                startActivity(intent)

                // Animasi halus
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                finish()
            } catch (e: Exception) {
                // Menangkap error jika Dashboard belum terdaftar di Manifest
                Toast.makeText(this, "Gagal pindah ke Dashboard: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }, 2500)
    }
}