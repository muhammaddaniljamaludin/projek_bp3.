package com.example.tugas_projekbp3

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val imgIllustration = findViewById<ImageView>(R.id.imgIllustration)
        val layoutWelcome = findViewById<LinearLayout>(R.id.layoutWelcome)
        val btnStart = findViewById<Button>(R.id.btnStart)

        // --- ANIMASI MASUK (ENTRANCE) ---
        imgIllustration.alpha = 0f
        imgIllustration.animate().alpha(1f).setDuration(1000).start()

        layoutWelcome.translationY = 100f
        layoutWelcome.alpha = 0f
        layoutWelcome.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(1000)
            .setStartDelay(500)
            .start()

        // --- ANIMASI TOMBOL (HOVER/TOUCH EFFECT) ---
        btnStart.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // Mengecil saat ditekan
                    v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    // Kembali ke ukuran semula
                    v.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                }
            }
            false // Kembalikan false agar onClick tetap jalan
        }

        // Pindah halaman
        btnStart.setOnClickListener {
            val intent = Intent(this, sigin::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }
}