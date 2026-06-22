package com.example.telecure.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicalRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: MedicalRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<MedicalRecordEntity>)

    @Delete
    suspend fun deleteRecord(record: MedicalRecordEntity)

    @Query("SELECT * FROM medical_records WHERE patientId = :patientId ORDER BY uploadedAt DESC")
    fun getPatientRecords(patientId: String): Flow<List<MedicalRecordEntity>>

    @Query("SELECT * FROM medical_records WHERE recordId = :id")
    suspend fun getRecordById(id: String): MedicalRecordEntity?

    @Query("DELETE FROM medical_records WHERE patientId = :patientId")
    suspend fun clearPatientRecords(patientId: String)
}
