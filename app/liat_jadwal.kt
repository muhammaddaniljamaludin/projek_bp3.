package com.example.tugas_projekbp3

import android.content.Context
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import java.util.*

class liat_jadwal : AppCompatActivity() {

    private lateinit var containerTugas: LinearLayout
    private lateinit var tvGreeting: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lihat_jadwal)

        containerTugas = findViewById(R.id.containerTugas)
        tvGreeting = findViewById(R.id.tvGreeting)
        val btnKembali = findViewById<Button>(R.id.btnKembali)

        btnKembali.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        loadDataRealtime()
    }

    private fun loadDataRealtime() {
        val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)

        // 1. Sapaan Realtime
        val namaUser = sharedPref.getString("USER_NAME", "User")
        val jam = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val sapaan = when (jam) {
            in 4..10 -> "Selamat Pagi"
            in 11..14 -> "Selamat Siang"
            in 15..17 -> "Selamat Sore"
            else -> "Selamat Malam"
        }
        tvGreeting.text = "$sapaan,\n$namaUser"

        // 2. Ambil Data Tugas
        containerTugas.removeAllViews()
        val setTugas = sharedPref.getStringSet("DAFTAR_TUGAS_SET", mutableSetOf())

        if (setTugas.isNullOrEmpty()) {
            val emptyText = TextView(this).apply {
                text = "Belum ada jadwal tersimpan"
                textAlignment = View.TEXT_ALIGNMENT_CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                setPadding(0, 100, 0, 0)
            }
            containerTugas.addView(emptyText)
        } else {
            // Urutkan data agar yang terbaru bisa muncul (opsional)
            setTugas.forEach { data ->
                val bagian = data.split("|")
                // Logika Adaptif: Handle data lama (2 bagian) dan data baru (3 bagian)
                when (bagian.size) {
                    3 -> tambahKartuTugas(bagian[0], bagian[1], bagian[2])
                    2 -> tambahKartuTugas(bagian[0], bagian[1], "Belum diset")
                    else -> { /* data rusak, abaikan */ }
                }
            }
        }
    }

    private fun tambahKartuTugas(judul: String, tanggalMulai: String, tenggat: String) {
        val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)

        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
            radius = 32f
            cardElevation = 8f
            setContentPadding(40, 40, 40, 40)
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        val textContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val txtJudul = TextView(this).apply {
            text = judul
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            setTextColor(android.graphics.Color.BLACK)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val txtTanggal = TextView(this).apply {
            // Menghindari double kata "Mulai:"
            text = if (tanggalMulai.contains("Mulai:")) tanggalMulai else "Mulai: $tanggalMulai"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        }

        val txtTenggat = TextView(this).apply {
            text = if (tenggat.contains("Tenggat:")) tenggat else "Tenggat: $tenggat"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(android.graphics.Color.RED)
            setTypeface(null, android.graphics.Typeface.ITALIC)
        }

        val cb = CheckBox(this)

        cb.setOnCheckedChangeListener { _, isChecked ->
            val editor = sharedPref.edit()
            val selesaiLama = sharedPref.getInt("TUGAS_SELESAI", 0)

            if (isChecked) {
                editor.putInt("TUGAS_SELESAI", selesaiLama + 1)
                textContainer.alpha = 0.5f
            } else {
                if (selesaiLama > 0) editor.putInt("TUGAS_SELESAI", selesaiLama - 1)
                textContainer.alpha = 1.0f
            }
            editor.apply()
        }

        textContainer.addView(txtJudul)
        textContainer.addView(txtTanggal)
        textContainer.addView(txtTenggat)
        row.addView(textContainer)
        row.addView(cb)
        card.addView(row)

        containerTugas.addView(card)
    }
}