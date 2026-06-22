package com.example.telecure.utils

object Constants {
    // Firebase Collections
    const val COLLECTION_USERS = "users"
    const val COLLECTION_DOCTORS = "doctors"
    const val COLLECTION_APPOINTMENTS = "appointments"
    const val COLLECTION_MESSAGES = "messages"
    const val COLLECTION_PRESCRIPTIONS = "prescriptions"
    const val COLLECTION_MEDICAL_RECORDS = "medical_records"
    const val COLLECTION_NOTIFICATIONS = "notifications"
    const val COLLECTION_CHATS = "chats"

    // Firebase Realtime DB Paths
    const val PATH_PRESENCE = "presence"
    const val PATH_VIDEO_CALLS = "video_calls"

    // SharedPreferences Keys
    const val PREF_NAME = "TeleCurePrefs"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_USER_NAME = "user_name"
    const val KEY_USER_TYPE = "user_type"
    const val KEY_IS_LOGGED_IN = "is_logged_in"
    const val KEY_FCM_TOKEN = "fcm_token"

    // User Types
    const val USER_TYPE_PATIENT = "patient"
    const val USER_TYPE_DOCTOR = "doctor"

    // Appointment Status
    const val STATUS_PENDING = "pending"
    const val STATUS_CONFIRMED = "confirmed"
    const val STATUS_COMPLETED = "completed"
    const val STATUS_CANCELLED = "cancelled"

    // Intent Keys
    const val EXTRA_DOCTOR_ID = "doctor_id"
    const val EXTRA_APPOINTMENT_ID = "appointment_id"
    const val EXTRA_CHAT_ID = "chat_id"
    const val EXTRA_USER_ID = "user_id"
    const val EXTRA_CHANNEL_NAME = "channel_name"

    // Agora App ID - Replace with your Agora App ID
    const val AGORA_APP_ID = "2dedccea2d83461799618ec5297e88c3"

    // Notification Channels
    const val CHANNEL_ID = "telecure_channel"
    const val CHANNEL_NAME = "TeleCure Notifications"

    // Notification Types
    const val NOTIF_TYPE_APPOINTMENT = "appointment"
    const val NOTIF_TYPE_MESSAGE = "message"
    const val NOTIF_TYPE_PRESCRIPTION = "prescription"
    const val NOTIF_TYPE_GENERAL = "general"

    // Date Formats
    const val DATE_FORMAT_DISPLAY = "dd MMM yyyy"
    const val DATE_FORMAT_TIME = "hh:mm a"
    const val DATE_FORMAT_FULL = "dd MMM yyyy, hh:mm a"
    const val DATE_FORMAT_STORAGE = "yyyy-MM-dd"

    // Storage Paths
    const val STORAGE_PROFILE_IMAGES = "profile_images"
    const val STORAGE_MEDICAL_RECORDS = "medical_records"
    const val STORAGE_PRESCRIPTIONS = "prescriptions"

    // Medical Specialties
    val SPECIALTIES = listOf(
        "General Physician",
        "Cardiologist",
        "Dermatologist",
        "Neurologist",
        "Orthopedist",
        "Pediatrician",
        "Psychiatrist",
        "Gynecologist",
        "Ophthalmologist",
        "ENT Specialist",
        "Endocrinologist",
        "Gastroenterologist",
        "Pulmonologist",
        "Urologist",
        "Oncologist"
    )
}
