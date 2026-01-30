package com.example.tugas_projekbp3

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Gravity
import android.view.animation.AnimationUtils
import android.view.animation.LayoutAnimationController
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import java.util.*

class liat_jadwal : AppCompatActivity() {

    private lateinit var containerTugas: LinearLayout
    private lateinit var calendarView: CalendarView
    private lateinit var tvGreeting: TextView
    private var filterTanggal: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lihat_jadwal)

        containerTugas = findViewById(R.id.containerTugas)
        calendarView = findViewById(R.id.calendarView)
        tvGreeting = findViewById(R.id.tvGreeting)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            filterTanggal = "$dayOfMonth/${month + 1}/$year"
            loadDataTugas()
        }

        btnBack.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        updateGreeting()
        loadDataTugas()
    }

    private fun updateGreeting() {
        val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)
        val namaUser = sharedPref.getString("USER_NAME", "User")
        val jam = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        val sapaan = when (jam) {
            in 4..10 -> "Selamat Pagi"
            in 11..14 -> "Selamat Siang"
            in 15..17 -> "Selamat Sore"
            else -> "Selamat Malam"
        }

        tvGreeting.text = "$sapaan,\n$namaUser"
    }

    private fun loadDataTugas() {
        containerTugas.removeAllViews()

        val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)
        val setTugas = sharedPref.getStringSet("DAFTAR_TUGAS_SET", mutableSetOf())
        var dataDitemukan = false

        setTugas?.forEach { data ->
            val bagian = data.split("|")
            if (bagian.size >= 4) {
                val tglPilih = bagian[1].trim()
                if (filterTanggal == null || tglPilih == filterTanggal) {
                    tambahKartu(bagian[0], bagian[1], bagian[2], bagian[3], data)
                    dataDitemukan = true
                }
            }
        }

        if (dataDitemukan) {
            val anim = AnimationUtils.loadAnimation(this, R.anim.muncul_bawah)
            val controller = LayoutAnimationController(anim)
            controller.delay = 0.15f
            containerTugas.layoutAnimation = controller
            containerTugas.startLayoutAnimation()
        }
    }

    private fun tambahKartu(judul: String, tglPilih: String, deadline: String, desc: String, rawData: String) {
        val card = MaterialCardView(this).apply {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 0, 30)
            layoutParams = params
            setCardBackgroundColor(Color.WHITE)
            radius = 32f
            cardElevation = 8f
            setContentPadding(40, 40, 40, 40)
        }

        val layoutUtama = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        layoutUtama.addView(TextView(this).apply {
            text = judul
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1A5E"))
        })

        val rowInfo = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        rowInfo.addView(TextView(this).apply {
            text = tglPilih
            textSize = 11f
            setTextColor(Color.GRAY)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        rowInfo.addView(TextView(this).apply {
            text = "Tenggat: $deadline"
            textSize = 11f
            setTextColor(Color.parseColor("#D32F2F"))
            setTypeface(null, Typeface.BOLD)
        })
        layoutUtama.addView(rowInfo)

        layoutUtama.addView(TextView(this).apply {
            text = desc
            textSize = 14f
            setTextColor(Color.BLACK)
            setPadding(0, 10, 0, 10)
        })

        val rowAksi = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
        }

        val btnEdit = ImageView(this).apply {
            setImageResource(R.drawable.edit)
            val params = LinearLayout.LayoutParams(80, 80)
            params.setMargins(0, 0, 20, 0)
            layoutParams = params
            scaleType = ImageView.ScaleType.FIT_CENTER
            setOnClickListener { tampilkanPopupKonfirmasiEdit(judul, rawData) }
        }

        val cb = CheckBox(this).apply {
            buttonTintList = ColorStateList.valueOf(Color.parseColor("#1A1A5E"))
            scaleX = 0.85f
            scaleY = 0.85f
        }
        cb.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) tampilkanPopupSelesai(judul, rawData)
        }

        rowAksi.addView(btnEdit)
        rowAksi.addView(cb)
        layoutUtama.addView(rowAksi)
        card.addView(layoutUtama)
        containerTugas.addView(card)
    }

    // FUNGSI STYLE: Memberikan background biru dan teks putih pada kedua tombol
    private fun styleDialogButtons(dialog: AlertDialog) {
        val bgTombolBlue = GradientDrawable().apply {
            cornerRadius = 15f
            setColor(Color.parseColor("#1A1A5E")) // Dark Blue solid
        }

        // 1. Atur Tombol POSITIVE (Ya / Hapus)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).apply {
            background = bgTombolBlue
            setTextColor(Color.WHITE)
            setPadding(35, 10, 35, 10)
            val params = layoutParams as LinearLayout.LayoutParams
            params.setMargins(15, 0, 15, 0)
            layoutParams = params
        }

        // 2. Atur Tombol NEGATIVE (Batal)
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).apply {
            background = bgTombolBlue
            setTextColor(Color.WHITE) // Teks putih agar terlihat jelas di background biru
            setPadding(35, 10, 35, 10)
            val params = layoutParams as LinearLayout.LayoutParams
            params.setMargins(15, 0, 15, 0)
            layoutParams = params
        }
    }

    private fun tampilkanPopupKonfirmasiEdit(judul: String, rawData: String) {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Konfirmasi Edit")
            .setMessage("Apakah Anda ingin mengedit jadwal '$judul'?")
            .setPositiveButton("Ya") { _, _ ->
                val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)
                val setBaru = HashSet(sharedPref.getStringSet("DAFTAR_TUGAS_SET", mutableSetOf()) ?: emptySet())
                setBaru.remove(rawData)
                sharedPref.edit().putStringSet("DAFTAR_TUGAS_SET", setBaru).apply()

                val intent = Intent(this, buat_jadwal::class.java).apply {
                    putExtra("JUDUL_LAMA", judul)
                    putExtra("IS_EDIT", true)
                }
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Batal", null)
            .create()

        dialog.show()
        styleDialogButtons(dialog)
    }

    private fun tampilkanPopupSelesai(judulTugas: String, rawData: String) {
        val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)
        val dialog = AlertDialog.Builder(this)
            .setTitle("Tugas Selesai")
            .setMessage("Hapus '$judulTugas'?")
            .setCancelable(false)
            .setPositiveButton("Hapus") { _, _ ->
                val setBaru = HashSet(sharedPref.getStringSet("DAFTAR_TUGAS_SET", mutableSetOf()) ?: emptySet())
                if (setBaru.remove(rawData)) {
                    val count = sharedPref.getInt("TUGAS_SELESAI", 0)
                    sharedPref.edit().putStringSet("DAFTAR_TUGAS_SET", setBaru)
                        .putInt("TUGAS_SELESAI", count + 1).apply()
                }
                loadDataTugas()
            }
            .setNegativeButton("Batal") { d, _ ->
                d.dismiss()
                loadDataTugas()
            }
            .create()

        dialog.show()
        styleDialogButtons(dialog)
    } }