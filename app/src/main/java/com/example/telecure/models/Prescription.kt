package com.example.telecure.models

data class Prescription(
    val prescriptionId: String = "",
    val appointmentId: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val diagnosis: String = "",
    val medications: List<Medication> = emptyList(),
    val instructions: String = "",
    val followUpDate: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val fileUrl: String = ""
)

data class Medication(
    val name: String = "",
    val dosage: String = "",
    val frequency: String = "",
    val duration: String = "",
    val notes: String = ""
)
