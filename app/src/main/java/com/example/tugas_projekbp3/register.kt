package com.example.tugas_projekbp3

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class register : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // 1. Inisialisasi semua View dari XML
        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnRegisterSubmit = findViewById<Button>(R.id.btnRegisterSubmit)
        val tvLoginLink = findViewById<TextView>(R.id.tvLoginLink)

        // 2. Logika ketika tombol "Daftar" diklik
        btnRegisterSubmit.setOnClickListener {
            val name = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            // Validasi bertingkat
            if (name.isEmpty()) {
                etFullName.error = "Nama lengkap harus diisi!"
                etFullName.requestFocus()
            } else if (email.isEmpty()) {
                etEmail.error = "Email tidak boleh kosong!"
                etEmail.requestFocus()
            } else if (pass.isEmpty()) {
                etPassword.error = "Password tidak boleh kosong!"
                etPassword.requestFocus()
            } else if (pass.length < 6) {
                etPassword.error = "Password minimal 6 karakter!"
                etPassword.requestFocus()
            } else {
                // JIKA SEMUA TERISI: Proses ke Login
                Toast.makeText(this, "Akun Berhasil Dibuat!", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, login::class.java)
                startActivity(intent)
                finish() // Agar user tidak bisa kembali ke halaman daftar dengan tombol back
            }
        }

        // 3. Logika teks "Masuk" (Pindah ke Login jika sudah punya akun)
        tvLoginLink.setOnClickListener {
            val intent = Intent(this, login::class.java)
            startActivity(intent)
            finish()
        }
    }
}