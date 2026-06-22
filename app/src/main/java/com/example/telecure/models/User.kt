package com.example.telecure.models

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val bloodGroup: String = "",
    val profileImageUrl: String = "",
    val userType: String = "patient",
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val address: String = "",
    val emergencyContact: String = "",
    val allergies: String = "",
    val medicalHistory: String = ""
)
