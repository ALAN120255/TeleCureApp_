package com.example.telecure.network

import com.example.telecure.models.Doctor
import com.example.telecure.models.User
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Doctors
    @GET("doctors")
    suspend fun getDoctors(
        @Query("specialty") specialty: String? = null,
        @Query("available") available: Boolean? = null
    ): Response<List<Doctor>>

    @GET("doctors/{id}")
    suspend fun getDoctorById(@Path("id") doctorId: String): Response<Doctor>

    // Users
    @GET("users/{id}")
    suspend fun getUserById(@Path("id") userId: String): Response<User>

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") userId: String, @Body user: User): Response<User>

    // Notifications - FCM
    @POST("notifications/send")
    suspend fun sendNotification(@Body payload: Map<String, Any>): Response<Map<String, Any>>
}
