package com.example.nglapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class SendActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_send)

        val etTargetEmail = findViewById<EditText>(R.id.etTargetEmail)
        val etMessage = findViewById<EditText>(R.id.etMessage)
        val btnSendNow = findViewById<Button>(R.id.btnSendNow)

        // Referensi ke Database "messages"
        val dbRef = FirebaseDatabase.getInstance().getReference("messages")

        btnSendNow.setOnClickListener {
            val targetEmail = etTargetEmail.text.toString().trim()
            val content = etMessage.text.toString().trim()

            if (targetEmail.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, "Isi tujuan dan pesan dulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 1. Generate ID Unik
            val msgId = dbRef.push().key!!

            // 2. Acak Warna (1=Pink, 2=Orange, 3=Purple)
            val randomColor = (1..3).random()

            // 3. Buat Object Message (TANPA UID PENGIRIM = ANONYMOUS)
            val message = Message(
                id = msgId,
                toUser = targetEmail, // Pesan ini buat siapa?
                content = content,
                timestamp = System.currentTimeMillis(),
                colorCode = randomColor
            )

            // 4. Kirim ke Firebase
            dbRef.child(msgId).setValue(message)
                .addOnSuccessListener {
                    // --- UPDATE DI SINI: PANGGIL NOTIFIKASI ---
                    showNotification()

                    Toast.makeText(this, "Pesan Terkirim Secara Rahasia!", Toast.LENGTH_SHORT).show()
                    finish() // Tutup halaman ini, balik ke Inbox
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal kirim: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // --- FUNGSI NOTIFIKASI ---
    private fun showNotification() {
        val channelId = "ngl_notification"
        val notificationId = 1

        // 1. Buat Channel (Wajib untuk Android 8.0+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val name = "Pesan Terkirim"
            val descriptionText = "Notifikasi saat pesan berhasil dikirim"
            val importance = android.app.NotificationManager.IMPORTANCE_DEFAULT
            val channel = android.app.NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: android.app.NotificationManager =
                getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        // 2. Buat Notifikasinya
        val builder = androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_email) // Ikon surat
            .setContentTitle("Berhasil!")
            .setContentText("Pesan rahasia kamu telah terkirim.")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        // 3. Tampilkan (Cek Izin dulu untuk Android 13+)
        if (androidx.core.app.ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            // Kalau belum diizinkan, minta izin (biasanya hanya perlu di Android 13)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
            return
        }

        // Tembak Notifikasi
        androidx.core.app.NotificationManagerCompat.from(this).notify(notificationId, builder.build())
    }
}