package com.example.telecure.network

import com.example.telecure.utils.Constants
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class VideoCallService {

    private val rtdb = FirebaseDatabase.getInstance()
    private val callsRef = rtdb.getReference(Constants.PATH_VIDEO_CALLS)
    private val presenceRef = rtdb.getReference(Constants.PATH_PRESENCE)

    data class CallSession(
        val channelName: String = "",
        val callerId: String = "",
        val receiverId: String = "",
        val status: String = "ringing",  // ringing, active, ended
        val startedAt: Long = 0L
    )

    suspend fun initiateCall(channelName: String, callerId: String, receiverId: String): Result<Boolean> {
        return try {
            val session = CallSession(
                channelName = channelName,
                callerId = callerId,
                receiverId = receiverId,
                status = "ringing",
                startedAt = System.currentTimeMillis()
            )
            callsRef.child(channelName).setValue(session).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCallStatus(channelName: String, status: String): Result<Boolean> {
        return try {
            callsRef.child(channelName).child("status").setValue(status).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun endCall(channelName: String): Result<Boolean> {
        return try {
            callsRef.child(channelName).child("status").setValue("ended").await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeCallStatus(channelName: String): Flow<String> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val status = snapshot.child("status").getValue(String::class.java) ?: "unknown"
                trySend(status)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        callsRef.child(channelName).addValueEventListener(listener)
        awaitClose { callsRef.child(channelName).removeEventListener(listener) }
    }

    suspend fun setUserPresence(userId: String, isOnline: Boolean) {
        try {
            val presenceData = mapOf(
                "online" to isOnline,
                "lastSeen" to System.currentTimeMillis()
            )
            presenceRef.child(userId).setValue(presenceData).await()
            if (isOnline) {
                presenceRef.child(userId).child("online")
                    .onDisconnect().setValue(false)
            }
        } catch (_: Exception) { }
    }

    fun observeUserPresence(userId: String): Flow<Boolean> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val online = snapshot.child("online").getValue(Boolean::class.java) ?: false
                trySend(online)
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        presenceRef.child(userId).addValueEventListener(listener)
        awaitClose { presenceRef.child(userId).removeEventListener(listener) }
    }
}
