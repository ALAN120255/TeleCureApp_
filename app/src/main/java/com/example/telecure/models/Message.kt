package com.example.telecure.models

data class Message(
    val messageId: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val receiverId: String = "",
    val content: String = "",
    val messageType: String = "text", // text, image, file
    val imageUrl: String = "",
    val fileUrl: String = "",
    val fileName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val isDelivered: Boolean = false
)
