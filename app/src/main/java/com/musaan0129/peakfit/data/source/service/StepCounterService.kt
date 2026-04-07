package com.musaan0129.peakfit.data.source.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.edit
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.musaan0129.peakfit.MainActivity
import com.musaan0129.peakfit.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StepCounterService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var initialSteps = -1
    private val prefs by lazy { getSharedPreferences("steps_pref", MODE_PRIVATE) }

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onCreate() {
        super.onCreate()
        startForegroundService()
        startStepSensor()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startForegroundService() {
        val channelId = "step_counter_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Step Counter Service",
                NotificationManager.IMPORTANCE_LOW
            )

            // KOREKSI: Panggil getSystemService secara langsung
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        val notificationIntent = Intent(this, MainActivity::class.java)

        // KOREKSI: Tambahkan FLAG_UPDATE_CURRENT agar intent bisa diperbarui
        val pending = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("PeakFit Menghitung Langkah...")
            .setContentText("Pelacakan langkah sedang berjalan di latar belakang.")
            .setSmallIcon(R.drawable.outline_steps_24) // Pastikan ikon ini ada di drawable Anda
            .setContentIntent(pending)
            .setOngoing(true) // Memastikan notifikasi tidak bisa di-swipe user
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                1,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
            )
        } else {
            startForeground(1, notification)
        }
    }

    private fun startStepSensor() {
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        if (sensor != null) {
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        } else {
            // HP tidak memiliki sensor pedometer
            stopSelf()
        }
    }

    override fun onDestroy() {
        if (::sensorManager.isInitialized) {
            sensorManager.unregisterListener(this)
        }
        super.onDestroy()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return

        val totalSteps = event.values[0].toInt()

        // Membaca offset langkah jika service pernah terhenti sebelumnya
        if (initialSteps == -1) {
            initialSteps = prefs.getInt("initial_steps_offset", totalSteps)
            // Simpan offset agar jika service mati/hidup, perhitungannya tidak mulai dari 0 lagi
            prefs.edit { putInt("initial_steps_offset", initialSteps) }
        }

        val stepsToday = totalSteps - initialSteps

        // Cegah nilai negatif jika HP di-restart (sensor counter reset ke 0)
        if (stepsToday < 0) {
            initialSteps = totalSteps
            prefs.edit { putInt("initial_steps_offset", initialSteps) }
            return
        }

        saveSteps(stepsToday)
        checkDateChangeAndUpload(stepsToday)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun saveSteps(stepsToday: Int) {
        val today = dateFormat.format(Date())
        prefs.edit {
            putInt("steps_today", stepsToday)
            putString("last_saved_date", today)
        }
    }

    private fun checkDateChangeAndUpload(newSteps: Int) {
        val today = dateFormat.format(Date())
        val lastSaved = prefs.getString("last_saved_date", today)
        val oldSteps = prefs.getInt("steps_today", 0)

        if (today != lastSaved) {
            uploadToFirebase(oldSteps)

            // Reset offset untuk hari baru
            initialSteps = -1
            prefs.edit {
                putInt("steps_today", newSteps)
                putString("last_saved_date", today)
                putInt("initial_steps_offset", -1) // Reset state
            }
        }
    }

    private fun uploadToFirebase(steps: Int) {
        val userId = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        // Gunakan tanggal kemarin (lastSaved) karena hari sudah berganti
        val lastSaved = prefs.getString("last_saved_date", dateFormat.format(Date())) ?: return

        val data = mapOf(
            "date" to lastSaved,
            "steps" to steps
        )

        db.collection("users")
            .document(userId)
            .collection("daily_steps")
            .document(lastSaved) // Simpan dengan ID tanggal agar rapi
            .set(data)
    }
}