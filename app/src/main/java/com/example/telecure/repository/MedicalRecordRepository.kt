package com.example.telecure.repository

import android.net.Uri
import com.example.telecure.models.MedicalRecord
import com.example.telecure.models.Prescription
import com.example.telecure.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class MedicalRecordRepository {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val recordsRef = db.collection(Constants.COLLECTION_MEDICAL_RECORDS)
    private val prescriptionsRef = db.collection(Constants.COLLECTION_PRESCRIPTIONS)

    suspend fun uploadMedicalRecord(record: MedicalRecord, fileUri: Uri?): Result<MedicalRecord> {
        return try {
            val id = UUID.randomUUID().toString()
            var fileUrl = ""
            if (fileUri != null) {
                val storageRef = storage.reference
                    .child("${Constants.STORAGE_MEDICAL_RECORDS}/${record.patientId}/$id")
                storageRef.putFile(fileUri).await()
                fileUrl = storageRef.downloadUrl.await().toString()
            }
            val newRecord = record.copy(recordId = id, fileUrl = fileUrl)
            recordsRef.document(id).set(newRecord).await()
            Result.success(newRecord)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getPatientRecords(patientId: String): Flow<List<MedicalRecord>> = callbackFlow {
        val listener = recordsRef
            .whereEqualTo("patientId", patientId)
            .orderBy("uploadedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val records = snapshot?.documents?.mapNotNull {
                    it.toObject(MedicalRecord::class.java)
                } ?: emptyList()
                trySend(records)
            }
        awaitClose { listener.remove() }
    }

    suspend fun deleteMedicalRecord(recordId: String): Result<Boolean> {
        return try {
            recordsRef.document(recordId).delete().await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun savePrescription(prescription: Prescription): Result<Prescription> {
        return try {
            val id = UUID.randomUUID().toString()
            val newPrescription = prescription.copy(prescriptionId = id)
            prescriptionsRef.document(id).set(newPrescription).await()
            Result.success(newPrescription)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getPatientPrescriptions(patientId: String): Flow<List<Prescription>> = callbackFlow {
        val listener = prescriptionsRef
            .whereEqualTo("patientId", patientId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val prescriptions = snapshot?.documents?.mapNotNull {
                    it.toObject(Prescription::class.java)
                } ?: emptyList()
                trySend(prescriptions)
            }
        awaitClose { listener.remove() }
    }

    fun getNotifications(userId: String): Flow<List<com.example.telecure.models.Notification>> = callbackFlow {
        val listener = db.collection(Constants.COLLECTION_NOTIFICATIONS)
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val notifications = snapshot?.documents?.mapNotNull {
                    it.toObject(com.example.telecure.models.Notification::class.java)
                } ?: emptyList()
                trySend(notifications)
            }
        awaitClose { listener.remove() }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Boolean> {
        return try {
            db.collection(Constants.COLLECTION_NOTIFICATIONS)
                .document(notificationId).update("isRead", true).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
