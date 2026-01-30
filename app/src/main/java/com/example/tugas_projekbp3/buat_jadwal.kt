package com.example.tugas_projekbp3

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.app.NotificationCompat
import java.text.SimpleDateFormat
import java.util.*

class buat_jadwal : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buat_jadwal)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnBuat = findViewById<AppCompatButton>(R.id.btnBuatJadwal)
        val etJudul = findViewById<EditText>(R.id.etJudulTugas)
        val etTanggal = findViewById<EditText>(R.id.etTanggal)
        val etDeskripsi = findViewById<EditText>(R.id.etDeskripsi)
        val ivCalendar = findViewById<ImageView>(R.id.ivCalendarIcon)

        btnBack.setOnClickListener { finish() }

        // Request Izin Notif untuk Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }

        fun showCalendar() {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            val dpd = DatePickerDialog(this, { _, y, m, d ->
                val tglTerpilih = "$d/${m + 1}/$y"
                etTanggal.setText(tglTerpilih)
            }, year, month, day)

            dpd.show()

            // Warna tombol putih biar keliatan di background gelap
            dpd.getButton(DatePickerDialog.BUTTON_POSITIVE).setTextColor(Color.WHITE)
            dpd.getButton(DatePickerDialog.BUTTON_NEGATIVE).setTextColor(Color.WHITE)
        }

        etTanggal.setOnClickListener { showCalendar() }
        ivCalendar.setOnClickListener { showCalendar() }

        btnBuat.setOnClickListener {
            val judul = etJudul.text.toString().trim()
            val tgl = etTanggal.text.toString().trim()
            val desc = etDeskripsi.text.toString().trim()

            if (judul.isEmpty() || tgl.isEmpty() || desc.isEmpty()) {
                tampilkanPeringatan("Data Belum Lengkap", "Silakan isi semua kolom dulu, Bre!")
                return@setOnClickListener
            }

            try {
                val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
                val dateObj = sdf.parse(tgl)

                if (dateObj != null) {
                    val cal = Calendar.getInstance()
                    cal.time = dateObj
                    cal.add(Calendar.DAY_OF_YEAR, 7)
                    val deadlineOtomatis = sdf.format(cal.time)

                    val sharedPref = getSharedPreferences("DataTugas", Context.MODE_PRIVATE)
                    val setLama = sharedPref.getStringSet("DAFTAR_TUGAS_SET", mutableSetOf()) ?: mutableSetOf()
                    val setBaru = HashSet<String>(setLama)

                    setBaru.add("$judul|$tgl|$deadlineOtomatis|$desc")
                    sharedPref.edit().putStringSet("DAFTAR_TUGAS_SET", setBaru).apply()

                    // --- BALIKIN NOTIF & ALARM ---
                    tampilkanNotifInstan(judul)
                    setAlarm20Detik(judul)

                    val intentPopup = Intent(this, popup_succes_jadwal::class.java)
                    intentPopup.putExtra("TENGGAT_WAKTU", deadlineOtomatis)
                    startActivity(intentPopup)
                    finish()
                }
            } catch (e: Exception) {
                Log.e("ERROR_BUAT", "Gagal: ${e.message}")
            }
        }
    }

    private fun tampilkanNotifInstan(judul: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "notif_instan"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Info", NotificationManager.IMPORTANCE_HIGH)
            manager.createNotificationChannel(channel)
        }
        val notif = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Berhasil!")
            .setContentText("Jadwal '$judul' disimpan.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        manager.notify(1, notif)
    }

    private fun setAlarm20Detik(judul: String) {
        try {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(this, NotificationReceiver::class.java).apply {
                putExtra("JUDUL", judul)
            }
            val pIntent = PendingIntent.getBroadcast(
                this, System.currentTimeMillis().toInt(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val triggerTime = System.currentTimeMillis() + (20 * 1000)
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pIntent)
        } catch (e: Exception) {
            Log.e("ALARM_ERROR", e.message ?: "Error Alarm")
        }
    }

    private fun tampilkanPeringatan(judul: String, pesan: String) {
        val dialog = AlertDialog.Builder(this)
            .setTitle(judul)
            .setMessage(pesan)
            .setPositiveButton("Oke") { d, _ -> d.dismiss() }
            .create()

        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.WHITE)
    }
}