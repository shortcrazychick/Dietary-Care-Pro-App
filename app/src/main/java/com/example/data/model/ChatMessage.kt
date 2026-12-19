package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val channel: String = "General Kitchen", // "General Kitchen", "Urgent Broadcasts", "Shift Coverage", "Food Prep Line"
    val senderId: String,
    val senderName: String,
    val senderRole: String, // "Dietary Manager", "Lead Cook", "Dietary Aide"
    val messageText: String,
    val isUrgentAlert: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
