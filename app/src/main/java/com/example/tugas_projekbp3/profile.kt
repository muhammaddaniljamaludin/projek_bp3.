package com.example.tugas_projekbp3

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class profile : AppCompatActivity() {

    private lateinit var tvUserName: TextView
    private lateinit var tvCountTugas: TextView
    private lateinit var tvCountDone: TextView
    private lateinit var imgProfile: ImageView

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
            try {
                contentResolver.takePersistableUriPermission(it, takeFlags)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            imgProfile.setImageURI(it)
            saveProfileImage(it.toString())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        tvUserName = findViewById(R.id.tvUserName)
        tvCountTugas = findViewById(R.id.tvCountTugas)
        tvCountDone = findViewById(R.id.tvCountDone)
        imgProfile = findViewById(R.id.imgProfile)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnEditPhoto = findViewById<CardView>(R.id.btnEditPhoto)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val profileCard = findViewById<CardView>(R.id.profileImageCard)
        val statsCard = findViewById<CardView>(R.id.cardStats)
        val linearLayoutUser = findViewById<LinearLayout>(R.id.linearLayoutUser)

        jalankanAnimasi(profileCard, statsCard, linearLayoutUser)

        btnBack.setOnClickListener { finish() }
        btnEditPhoto.setOnClickListener { pickImageLauncher.launch("image/*") }

        // RESET DENGAN TOMBOL PUTIH
        btnReset.setOnClickListener {
            val dialog = AlertDialog.Builder(this)
                .setTitle("Reset Semua Data?")
                .setMessage("Tindakan ini akan menghapus semua jadwal tugas, statistik, dan foto profil Anda secara permanen.")
                .setPositiveButton("Ya, Reset") { _, _ ->
                    resetSemuaData()
                }
                .setNegativeButton("Batal", null)
                .create()

            dialog.show()

            // GANTI WARNA TOMBOL JADI PUTIH
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.WHITE)
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.WHITE)
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkanDataRealtime()
        loadProfileImage()
    }

    private fun jalankanAnimasi(profile: View, stats: View, detail: View) {
        profile.alpha = 0f
        profile.scaleX = 0.5f
        profile.scaleY = 0.5f
        stats.alpha = 0f
        stats.translationY = 80f
        detail.alpha = 0f
        detail.translationY = 80f

        profile.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(600).setInterpolator(DecelerateInterpolator()).start()
        stats.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(200).setInterpolator(DecelerateInterpolator()).start()
        detail.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(400).setInterpolator(DecelerateInterpolator()).start()
    }

    private fun tampilkanDataRealtime() {
        val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)

        tvUserName.text = sharedPref.getString("USER_NAME", "User")

        val setTugasAktif = sharedPref.getStringSet("DAFTAR_TUGAS_SET", mutableSetOf())
        val jumlahAktif = setTugasAktif?.size ?: 0
        val jumlahSelesai = sharedPref.getInt("TUGAS_SELESAI", 0)

        tvCountTugas.text = jumlahAktif.toString()
        tvCountDone.text = jumlahSelesai.toString()
    }

    private fun resetSemuaData() {
        val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)
        sharedPref.edit().apply {
            remove("DAFTAR_TUGAS_SET")
            putInt("TUGAS_SELESAI", 0)
            remove("USER_IMAGE")
            apply()
        }

        imgProfile.setImageResource(R.drawable.akun2)
        tampilkanDataRealtime()
        Toast.makeText(this, "Data berhasil dibersihkan!", Toast.LENGTH_SHORT).show()
    }

    private fun saveProfileImage(uriString: String) {
        getSharedPreferences("DataTugas", Context.MODE_PRIVATE).edit()
            .putString("USER_IMAGE", uriString).apply()
    }

    private fun loadProfileImage() {
        val savedUri = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)
            .getString("USER_IMAGE", null)
        if (savedUri != null) {
            try {
                imgProfile.setImageURI(Uri.parse(savedUri))
            } catch (e: Exception) {
                imgProfile.setImageResource(R.drawable.akun2)
            }
        }
    }
}