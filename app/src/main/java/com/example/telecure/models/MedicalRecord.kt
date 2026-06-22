package com.example.telecure.models

data class MedicalRecord(
    val recordId: String = "",
    val patientId: String = "",
    val title: String = "",
    val description: String = "",
    val recordType: String = "", // Lab Report, X-Ray, MRI, ECG, Other
    val fileUrl: String = "",
    val fileName: String = "",
    val uploadedAt: Long = System.currentTimeMillis(),
    val doctorId: String = "",
    val doctorName: String = "",
    val notes: String = ""
)
