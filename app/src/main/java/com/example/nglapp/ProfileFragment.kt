package com.example.nglapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvUsername = view.findViewById<TextView>(R.id.tvUsername)
        val tvLink = view.findViewById<TextView>(R.id.tvLink)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        // Ambil User yang sedang login
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            // Ambil nama dari email (misal: budi@gmail.com -> budi)
            val name = user.email?.split("@")?.get(0) ?: "User"
            tvUsername.text = "@$name"
            tvLink.text = "ngl.link/$name"
        }

        // Fitur Logout
        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            // Kembali ke LoginActivity
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}