package com.example.telecure.repository

import com.example.telecure.models.Appointment
import com.example.telecure.models.Doctor
import com.example.telecure.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AppointmentRepository {
    private val db = FirebaseFirestore.getInstance()
    private val appointmentsRef = db.collection(Constants.COLLECTION_APPOINTMENTS)
    private val doctorsRef = db.collection(Constants.COLLECTION_DOCTORS)

    suspend fun bookAppointment(appointment: Appointment): Result<Appointment> {
        return try {
            val id = UUID.randomUUID().toString()
            val newAppointment = appointment.copy(
                appointmentId = id,
                channelName = "telecure_${id.take(8)}"
            )
            appointmentsRef.document(id).set(newAppointment).await()
            Result.success(newAppointment)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getPatientAppointments(patientId: String): Flow<List<Appointment>> = callbackFlow {
        val listener = appointmentsRef
            .whereEqualTo("patientId", patientId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val appointments = snapshot?.documents?.mapNotNull {
                    it.toObject(Appointment::class.java)
                } ?: emptyList()
                trySend(appointments)
            }
        awaitClose { listener.remove() }
    }

    fun getDoctorAppointments(doctorId: String): Flow<List<Appointment>> = callbackFlow {
        val listener = appointmentsRef
            .whereEqualTo("doctorId", doctorId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val appointments = snapshot?.documents?.mapNotNull {
                    it.toObject(Appointment::class.java)
                } ?: emptyList()
                trySend(appointments)
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateAppointmentStatus(appointmentId: String, status: String): Result<Boolean> {
        return try {
            appointmentsRef.document(appointmentId).update(
                mapOf("status" to status, "updatedAt" to System.currentTimeMillis())
            ).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDoctors(specialty: String? = null): Result<List<Doctor>> {
        return try {
            val query = if (specialty != null)
                doctorsRef.whereEqualTo("specialty", specialty)
            else
                doctorsRef
            val snapshot = query.get().await()
            val doctors = snapshot.documents.mapNotNull { it.toObject(Doctor::class.java) }
            Result.success(doctors)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDoctorById(doctorId: String): Result<Doctor> {
        return try {
            val doc = doctorsRef.document(doctorId).get().await()
            val doctor = doc.toObject(Doctor::class.java) ?: throw Exception("Doctor not found")
            Result.success(doctor)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAppointmentById(appointmentId: String): Result<Appointment> {
        return try {
            val doc = appointmentsRef.document(appointmentId).get().await()
            val appointment = doc.toObject(Appointment::class.java) ?: throw Exception("Not found")
            Result.success(appointment)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
