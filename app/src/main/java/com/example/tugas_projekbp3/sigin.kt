package com.example.tugas_projekbp3

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class sigin : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sigin)

        val btnGoogle = findViewById<MaterialCardView>(R.id.btnGoogle)
        val btnCreate = findViewById<MaterialCardView>(R.id.btnCreateAccount)
        val btnMasuk = findViewById<MaterialCardView>(R.id.btnMasuk)

        btnGoogle.setOnClickListener {
            startActivity(Intent(this, google::class.java))
        }

        btnCreate.setOnClickListener {
            startActivity(Intent(this, register::class.java))
        }

        // Tombol Masuk mengarah ke halaman login manual
        btnMasuk.setOnClickListener {
            startActivity(Intent(this, login::class.java))
        }

        setupAnim(btnGoogle)
        setupAnim(btnCreate)
        setupAnim(btnMasuk)
    }

    private fun setupAnim(v: MaterialCardView) {
        v.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> view.animate().scaleX(0.97f).scaleY(0.97f).setDuration(100).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> view.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }
            false
        }
    }
}