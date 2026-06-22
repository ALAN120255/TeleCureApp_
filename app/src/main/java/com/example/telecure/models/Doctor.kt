package com.example.telecure.models

data class Doctor(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val specialty: String = "",
    val qualification: String = "",
    val experience: Int = 0,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val consultationFee: Double = 0.0,
    val profileImageUrl: String = "",
    val about: String = "",
    val hospital: String = "",
    val isAvailable: Boolean = true,
    val availableDays: List<String> = emptyList(),
    val languages: List<String> = listOf("English"),
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
