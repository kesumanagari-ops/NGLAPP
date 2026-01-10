package com.example.nglapp

data class Message(
    val id: String? = null,
    val toUser: String? = null, // Email penerima (PENTING: Biar gak salah alamat)
    val content: String? = null,
    val timestamp: Long = 0,
    val colorCode: Int = 1 // 1=Pink, 2=Orange, 3=Purple
)