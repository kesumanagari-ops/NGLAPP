package com.example.nglapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient

    // Variabel UI biar bisa diakses di fungsi lain
    private lateinit var progressBar: ProgressBar
    private lateinit var btnLogin: Button
    private lateinit var btnLoginGoogle: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        // 1. Cek Auto Login
        if (auth.currentUser != null) {
            goToMain()
        }

        // 2. Inisialisasi View
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnLoginGoogle = findViewById(R.id.btnLoginGoogle) // Tombol Google Baru
        progressBar = findViewById(R.id.progressBar)

        // 3. Konfigurasi Google Sign In (PENTING!)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id)) // String ini otomatis ada
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)


        // --- LOGIKA 1: LOGIN BIASA (EMAIL/PASS) ---
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString()
            val pass = etPassword.text.toString()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Isi email dan password dulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            showLoading(true) // Tampilkan loading

            // Coba Login
            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener {
                    Toast.makeText(this, "Welcome Back!", Toast.LENGTH_SHORT).show()
                    goToMain()
                }
                .addOnFailureListener {
                    // Kalau gagal login, coba Register otomatis
                    auth.createUserWithEmailAndPassword(email, pass)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Akun Baru Dibuat!", Toast.LENGTH_SHORT).show()
                            goToMain()
                        }
                        .addOnFailureListener { error ->
                            showLoading(false) // Sembunyikan loading
                            Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                        }
                }
        }

        // --- LOGIKA 2: LOGIN GOOGLE (BARU) ---
        btnLoginGoogle.setOnClickListener {
            signInGoogle()
        }
    }

    // --- FUNGSI PENDUKUNG ---

    // A. Memulai Intent Google
    private fun signInGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        launcher.launch(signInIntent)
    }

    // B. Menangkap Hasil dari Jendela Google
    private val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                Toast.makeText(this, "Google sign in failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // C. Tukar Token Google ke Firebase
    private fun firebaseAuthWithGoogle(idToken: String) {
        showLoading(true)
        val credential = GoogleAuthProvider.getCredential(idToken, null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Login Google Berhasil!", Toast.LENGTH_SHORT).show()
                    goToMain()
                } else {
                    showLoading(false)
                    Toast.makeText(this, "Authentication Failed.", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // D. Pindah Halaman
    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    // E. Mengatur Tampilan Loading (Biar rapi)
    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            progressBar.visibility = View.VISIBLE
            btnLogin.visibility = View.INVISIBLE // Sembunyikan tombol biar gak dipencet 2x
            btnLoginGoogle.visibility = View.INVISIBLE
        } else {
            progressBar.visibility = View.GONE
            btnLogin.visibility = View.VISIBLE
            btnLoginGoogle.visibility = View.VISIBLE
        }
    }
}