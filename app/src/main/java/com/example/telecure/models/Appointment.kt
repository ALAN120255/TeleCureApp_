package com.example.telecure.models

data class Appointment(
    val appointmentId: String = "",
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
