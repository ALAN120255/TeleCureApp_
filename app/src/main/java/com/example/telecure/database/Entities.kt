package com.example.telecure.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// ─── Entities ────────────────────────────────────────────────────────────────

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImageUrl: String = "",
    val userType: String = "patient",
    val bloodGroup: String = "",
    val dateOfBirth: String = "",
    val address: String = "",
    val allergies: String = "",
    val emergencyContact: String = "",
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey val appointmentId: String,
    val patientId: String = "",
    val patientName: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorSpecialty: String = "",
    val doctorImageUrl: String = "",
    val date: String = "",
    val timeSlot: String = "",
    val status: String = "pending",
    val consultationType: String = "video",
    val symptoms: String = "",
    val notes: String = "",
    val channelName: String = "",
    val consultationFee: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val messageId: String,
    val chatId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val receiverId: String = "",
    val content: String = "",
    val messageType: String = "text",
    val imageUrl: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "medical_records")
data class MedicalRecordEntity(
    @PrimaryKey val recordId: String,
    val patientId: String = "",
    val title: String = "",
    val description: String = "",
    val recordType: String = "",
    val fileUrl: String = "",
    val fileName: String = "",
    val uploadedAt: Long = System.currentTimeMillis(),
    val doctorName: String = "",
    val notes: String = ""
)

// ─── Type Converters ──────────────────────────────────────────────────────────

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return gson.toJson(value ?: emptyList<String>())
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }
}
