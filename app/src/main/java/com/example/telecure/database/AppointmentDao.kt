package com.example.telecure.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(appointments: List<AppointmentEntity>)

    @Update
    suspend fun updateAppointment(appointment: AppointmentEntity)

    @Delete
    suspend fun deleteAppointment(appointment: AppointmentEntity)

    @Query("SELECT * FROM appointments WHERE patientId = :patientId ORDER BY createdAt DESC")
    fun getPatientAppointments(patientId: String): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE doctorId = :doctorId ORDER BY createdAt DESC")
    fun getDoctorAppointments(doctorId: String): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE appointmentId = :id")
    suspend fun getAppointmentById(id: String): AppointmentEntity?

    @Query("UPDATE appointments SET status = :status WHERE appointmentId = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM appointments WHERE patientId = :patientId")
    suspend fun clearPatientAppointments(patientId: String)
}
