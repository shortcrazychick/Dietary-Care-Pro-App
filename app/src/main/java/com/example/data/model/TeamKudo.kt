package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class KudoBadgeType(
    val title: String,
    val emoji: String,
    val hexColor: Long,
    val description: String
) {
    ROCKSTAR_SERVICE("Rockstar Service", "🌟", 0xFFD97706, "Exceptional meal delivery & patient care"),
    CULINARY_MASTER("Culinary Master", "🍲", 0xFFEA580C, "Superb food quality & recipe mastery"),
    SHIFT_SAVER("Shift Saver", "⚡", 0xFF2563EB, "Stepped in & handled a heavy shift"),
    SAFETY_CHAMPION("Safety Champion", "🛡️", 0xFF059669, "Flawless sanitation, temps & DIA compliance"),
    PATIENT_HEALING("Patient Healing", "❤️", 0xFFDC2626, "Compassion & warmth for residents"),
    TEAM_PLAYER("Ultimate Team Player", "🤝", 0xFF7C3AED, "Always lending a helping hand")
}

@Entity(tableName = "team_kudos")
data class TeamKudo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val senderId: String,
    val senderName: String,
    val senderRole: String,
    val recipientId: String? = null,
    val recipientName: String, // e.g. "Chef Marcus Vance", "Tyler Briggs", "Entire Dietary Department"
    val badgeType: KudoBadgeType,
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val reactionHearts: Int = 0,
    val reactionClaps: Int = 0,
    val reactionFires: Int = 0,
    val reactionStars: Int = 0,
    val isPinnedByManager: Boolean = false
)
