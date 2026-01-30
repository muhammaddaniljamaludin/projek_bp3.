package com.example.tugas_projekbp3

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val judul = intent.getStringExtra("JUDUL") ?: "Tugas"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "channel_tenggat"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Tenggat", NotificationManager.IMPORTANCE_HIGH)
            manager.createNotificationChannel(channel)
        }
// Di dalam NotificationReceiver atau fungsi kirim notif
        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Waktu Pengumpulan Tiba!") // Lebih tegas
            .setContentText("Batas akhir untuk tugas '$judul' sudah tercapai.") // Sesuai Opsi C
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL) // Tambah getar & suara default
            .setAutoCancel(true)
            .build()

        manager.notify(2, notif)
    }
}