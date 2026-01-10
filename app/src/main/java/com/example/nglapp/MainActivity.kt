package com.example.nglapp

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView // JANGAN LUPA IMPORT INI
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var msgList: ArrayList<Message>
    private lateinit var dbRef: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Cek Login
        auth = FirebaseAuth.getInstance()
        if (auth.currentUser == null) {
            goToLogin() // Pindah ke fungsi biar rapi
            return
        }

        // --- UPDATE LOGOUT (BARU) ---
        val btnLogout = findViewById<ImageView>(R.id.btnLogout)
        btnLogout.setOnClickListener {
            // Proses Logout
            auth.signOut()
            Toast.makeText(this, "Berhasil Keluar", Toast.LENGTH_SHORT).show()
            goToLogin()
        }
        // ----------------------------

        // 2. Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)
        msgList = arrayListOf()

        // 3. Setup Tombol Kirim Pesan
        val fabSend = findViewById<FloatingActionButton>(R.id.fabSend)
        fabSend.setOnClickListener {
            val intent = Intent(this, SendActivity::class.java)
            startActivity(intent)
        }

        // 4. Ambil Data
        getMessagesData()

        val btnProfile = findViewById<ImageView>(R.id.btnProfile)
        btnProfile.setOnClickListener {
            // Pindah ke ProfileActivity (yang isinya Fragment)
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }

    // Fungsi kecil buat pindah ke Login
    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        // Hapus history biar gak bisa di-back
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun getMessagesData() {
        // ... (SAMA SEPERTI SEBELUMNYA, TIDAK PERLU DIUBAH) ...
        val currentUserEmail = auth.currentUser?.email
        dbRef = FirebaseDatabase.getInstance().getReference("messages")

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                msgList.clear()
                if (snapshot.exists()) {
                    for (msgSnap in snapshot.children) {
                        val msgData = msgSnap.getValue(Message::class.java)
                        if (msgData != null && msgData.toUser == currentUserEmail) {
                            msgList.add(msgData)
                        }
                    }
                    msgList.reverse()
                    recyclerView.adapter = MessageAdapter(msgList)
                }
            }
            override fun onCancelled(error: DatabaseError) { }
        })
    }
}