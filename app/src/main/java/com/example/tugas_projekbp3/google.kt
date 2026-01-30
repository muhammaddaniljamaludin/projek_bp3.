package com.example.tugas_projekbp3

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class google : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_google)

        window.setBackgroundDrawableResource(android.R.color.transparent)

        val accountContainer = findViewById<LinearLayout>(R.id.accountContainer)
        val layoutIzin = findViewById<LinearLayout>(R.id.layoutIzin)
        val loader = findViewById<ProgressBar>(R.id.loader)
        val cbSyarat = findViewById<CheckBox>(R.id.cbSyarat)
        val cbIzin = findViewById<CheckBox>(R.id.cbIzin)
        val btnIzinkan = findViewById<MaterialCardView>(R.id.btnIzinkan)

        // Sembunyikan izin dulu biar mirip foto awal
        layoutIzin.visibility = View.GONE
        btnIzinkan.visibility = View.GONE

        // Saat Akun diklik (Efek Foto 2)
        accountContainer.setOnClickListener {
            loader.visibility = View.VISIBLE

            // Simulasi loading 1 detik lalu munculkan checkbox
            accountContainer.postDelayed({
                loader.visibility = View.GONE
                layoutIzin.visibility = View.VISIBLE
                btnIzinkan.visibility = View.VISIBLE
            }, 1000)
        }

        btnIzinkan.setOnClickListener {
            if (cbSyarat.isChecked && cbIzin.isChecked) {
                loader.visibility = View.VISIBLE // Foto 5 (Loading sebelum pindah)

                val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)
                sharedPref.edit().putString("USER_NAME", "Muhammad Danil Jamaludin").apply()

                btnIzinkan.postDelayed({
                    startActivity(Intent(this, preparing::class.java))
                    finish()
                }, 1500)
            } else {
                Toast.makeText(this, "Harap centang semua!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}