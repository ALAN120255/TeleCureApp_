package com.example.telecure.repository

import com.example.telecure.models.Message
import com.example.telecure.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ChatRepository {
    private val db = FirebaseFirestore.getInstance()
    private val chatsRef = db.collection(Constants.COLLECTION_CHATS)

    fun getChatId(userId1: String, userId2: String): String {
        return if (userId1 < userId2) "${userId1}_${userId2}" else "${userId2}_${userId1}"
    }

    suspend fun sendMessage(message: Message): Result<Message> {
        return try {
            val msgId = UUID.randomUUID().toString()
            val newMsg = message.copy(messageId = msgId)
            val chatId = getChatId(message.senderId, message.receiverId)
            chatsRef.document(chatId)
                .collection(Constants.COLLECTION_MESSAGES)
                .document(msgId)
                .set(newMsg).await()
            // Update last message in chat metadata
            chatsRef.document(chatId).set(
                mapOf(
                    "chatId" to chatId,
                    "lastMessage" to message.content,
                    "lastMessageTime" to message.timestamp,
                    "participants" to listOf(message.senderId, message.receiverId)
                )
            ).await()
            Result.success(newMsg)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        val listener = chatsRef.document(chatId)
            .collection(Constants.COLLECTION_MESSAGES)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val messages = snapshot?.documents?.mapNotNull {
                    it.toObject(Message::class.java)
                } ?: emptyList()
                trySend(messages)
            }
        awaitClose { listener.remove() }
    }

    suspend fun markMessagesAsRead(chatId: String, userId: String): Result<Boolean> {
        return try {
            val unread = chatsRef.document(chatId)
                .collection(Constants.COLLECTION_MESSAGES)
                .whereEqualTo("receiverId", userId)
                .whereEqualTo("isRead", false)
                .get().await()
            val batch = db.batch()
            unread.documents.forEach { doc ->
                batch.update(doc.reference, "isRead", true)
            }
            batch.commit().await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUserChats(userId: String): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = chatsRef
            .whereArrayContains("participants", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val chats = snapshot?.documents?.mapNotNull { it.data } ?: emptyList()
                trySend(chats)
            }
        awaitClose { listener.remove() }
    }
}
