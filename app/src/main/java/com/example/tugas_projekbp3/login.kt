package com.example.tugas_projekbp3

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.textfield.TextInputEditText

class login : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // 1. Inisialisasi Komponen Input & Tombol
        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val cbAgree1 = findViewById<CheckBox>(R.id.cbAgree1)
        val cbAgree2 = findViewById<CheckBox>(R.id.cbAgree2)
        val btnMasuk = findViewById<AppCompatButton>(R.id.btnMasuk)

        // --- TAMBAHAN: Inisialisasi Link Daftar ---
        val tvRegisterLink = findViewById<TextView>(R.id.tvRegisterLink)

        // 2. Logika Pindah ke Halaman Register
        tvRegisterLink.setOnClickListener {
            // Pastikan nama class Register lu adalah 'register' (huruf kecil/besar sesuaikan)
            val intent = Intent(this, register::class.java)
            startActivity(intent)
        }

        // 3. Logika Tombol Masuk
        btnMasuk.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty()) {
                etUsername.error = "Username wajib diisi"
            } else if (password.isEmpty()) {
                etPassword.error = "Password wajib diisi"
            } else if (!cbAgree1.isChecked || !cbAgree2.isChecked) {
                Toast.makeText(this, "Centang kedua persetujuan!", Toast.LENGTH_SHORT).show()
            } else {
                // Simpan Nama ke SharedPreferences
                val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)
                val editor = sharedPref.edit()
                editor.putString("USER_NAME", username)
                editor.apply()

                // Pindah ke Loading (Preparing)
                val intent = Intent(this, preparing::class.java)

                // Menghapus history agar tidak bisa back ke login lagi setelah masuk
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}