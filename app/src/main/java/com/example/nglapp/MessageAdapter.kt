package com.example.nglapp

import android.app.AlertDialog
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase
import java.util.ArrayList

class MessageAdapter(private val msgList: ArrayList<Message>) :
    RecyclerView.Adapter<MessageAdapter.MsgViewHolder>() {

    class MsgViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardMessage: CardView = itemView.findViewById(R.id.cardMessage)
        val tvContent: TextView = itemView.findViewById(R.id.tvContent)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)

        // Tambahkan definisi tombol Edit & Delete
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete)
        val btnEdit: ImageView = itemView.findViewById(R.id.btnEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MsgViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_message, parent, false)
        return MsgViewHolder(view)
    }

    override fun onBindViewHolder(holder: MsgViewHolder, position: Int) {
        val currentMsg = msgList[position]

        // 1. Set Isi Pesan
        holder.tvContent.text = currentMsg.content

        // 2. Logika Warna-Warni
        val context = holder.itemView.context
        when (currentMsg.colorCode) {
            1 -> holder.cardMessage.setCardBackgroundColor(ContextCompat.getColor(context, R.color.ngl_pink))
            2 -> holder.cardMessage.setCardBackgroundColor(ContextCompat.getColor(context, R.color.ngl_orange))
            3 -> holder.cardMessage.setCardBackgroundColor(ContextCompat.getColor(context, R.color.ngl_purple))
            else -> holder.cardMessage.setCardBackgroundColor(ContextCompat.getColor(context, R.color.ngl_pink))
        }

        // 3. Logika Waktu
        val time = currentMsg.timestamp ?: 0L
        val diff = System.currentTimeMillis() - time
        val minutes = diff / 60000
        val hours = minutes / 60
        val days = hours / 24

        if (minutes < 1) holder.tvTime.text = "Just now"
        else if (minutes < 60) holder.tvTime.text = "${minutes}m ago"
        else if (hours < 24) holder.tvTime.text = "${hours}h ago"
        else holder.tvTime.text = "${days}d ago"

        // ==========================================
        // FITUR CRUD: DELETE (Hapus Pesan)
        // ==========================================
        holder.btnDelete.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Hapus Pesan")
                .setMessage("Yakin mau menghapus pesan ini?")
                .setPositiveButton("Hapus") { _, _ ->
                    // Pastikan 'messages' sesuai dengan nama tabel di Firebase kamu
                    if (currentMsg.id != null) {
                        FirebaseDatabase.getInstance().getReference("messages")
                            .child(currentMsg.id)
                            .removeValue()
                            .addOnSuccessListener {
                                Toast.makeText(context, "Pesan terhapus!", Toast.LENGTH_SHORT).show()
                            }
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        // ==========================================
        // FITUR CRUD: UPDATE (Edit Pesan)
        // ==========================================
        holder.btnEdit.setOnClickListener {
            val builder = AlertDialog.Builder(context)
            builder.setTitle("Edit Pesan")

            // Buat kolom input text dalam dialog
            val input = EditText(context)
            input.setText(currentMsg.content) // Isi dengan pesan lama
            builder.setView(input)

            builder.setPositiveButton("Update") { _, _ ->
                val newText = input.text.toString()
                if (currentMsg.id != null && newText.isNotEmpty()) {
                    // Update ke Firebase
                    FirebaseDatabase.getInstance().getReference("messages")
                        .child(currentMsg.id)
                        .child("content") // Update field 'content'
                        .setValue(newText)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Pesan berhasil diedit!", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            builder.setNegativeButton("Batal", null)
            builder.show()
        }
    }

    override fun getItemCount(): Int {
        return msgList.size
    }
}