package com.example.telecure.activities

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.telecure.adapters.ChatAdapter
import com.example.telecure.databinding.ActivityChatBinding
import com.example.telecure.models.Message
import com.example.telecure.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var adapter: ChatAdapter
    private val db = FirebaseFirestore.getInstance()

    private var chatId     = ""
    private var receiverId = ""
    private var myId       = ""
    private var myName     = "" // resolved from Firestore so the OTHER party sees a real name, not "Me"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        myId       = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        receiverId = intent.getStringExtra(Constants.EXTRA_USER_ID) ?: ""
        val receiverName = intent.getStringExtra("receiver_name") ?: "Chat"

        supportActionBar?.title = receiverName
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (receiverId.isEmpty() || myId.isEmpty()) {
            showNoChatPlaceholder()
            return
        }

        // Deterministic chat room id so both sides always land in the same
        // Firestore subcollection regardless of who started the conversation.
        chatId = if (myId < receiverId) "${myId}_${receiverId}" else "${receiverId}_${myId}"

        adapter = ChatAdapter(myId)
        binding.rvMessages.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        binding.rvMessages.adapter = adapter

        resolveMyName {
            listenMessages()
            binding.btnSend.setOnClickListener {
                val text = binding.etMessage.text.toString().trim()
                if (text.isEmpty()) return@setOnClickListener
                sendMessage(text)
                binding.etMessage.text?.clear()
            }
        }
    }

    /** Looks up the logged-in user's real name from users/ or doctors/ before enabling chat. */
    private fun resolveMyName(onReady: () -> Unit) {
        db.collection(Constants.COLLECTION_USERS).document(myId).get()
            .addOnSuccessListener { doc ->
                myName = doc.getString("name") ?: FirebaseAuth.getInstance().currentUser?.email ?: "User"
                onReady()
            }
            .addOnFailureListener {
                myName = FirebaseAuth.getInstance().currentUser?.email ?: "User"
                onReady()
            }
    }

    private fun showNoChatPlaceholder() {
        binding.tvEmpty.text =
            "To chat with a doctor:\n\n1. Go to Find Doctor\n2. Select a doctor\n3. Book an appointment\n4. Tap 'Chat' on your appointment card"
        binding.tvEmpty.visibility = View.VISIBLE
        binding.etMessage.isEnabled = false
        binding.btnSend.isEnabled = false
    }

    private fun listenMessages() {
        // Real-time listener — sorts in memory so no composite index is required.
        db.collection(Constants.COLLECTION_CHATS).document(chatId)
            .collection("messages")
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener

                val msgs = snap.documents.mapNotNull { doc ->
                    try {
                        Message(
                            messageId  = doc.getString("messageId")  ?: doc.id,
                            chatId     = chatId,
                            senderId   = doc.getString("senderId")   ?: "",
                            senderName = doc.getString("senderName") ?: "",
                            receiverId = doc.getString("receiverId") ?: "",
                            content    = doc.getString("content")    ?: "",
                            timestamp  = doc.getLong("timestamp")    ?: 0L,
                            isRead     = doc.getBoolean("isRead")    ?: false
                        )
                    } catch (e: Exception) { null }
                }.sortedBy { it.timestamp }

                adapter.submitList(msgs)
                if (msgs.isNotEmpty()) {
                    binding.rvMessages.post { binding.rvMessages.scrollToPosition(msgs.size - 1) }
                }
                binding.tvEmpty.visibility = if (msgs.isEmpty()) View.VISIBLE else View.GONE

                // Mark incoming messages as read once they're visible
                markIncomingAsRead(snap.documents)
            }
    }

    private fun markIncomingAsRead(docs: List<com.google.firebase.firestore.DocumentSnapshot>) {
        docs.forEach { doc ->
            val senderId = doc.getString("senderId")
            val isRead   = doc.getBoolean("isRead") ?: false
            if (senderId == receiverId && !isRead) {
                doc.reference.update("isRead", true)
            }
        }
    }

    private fun sendMessage(content: String) {
        if (myId.isEmpty() || receiverId.isEmpty()) return
        val msgId = UUID.randomUUID().toString()
        val msg = hashMapOf(
            "messageId"   to msgId,
            "chatId"      to chatId,
            "senderId"    to myId,
            "senderName"  to myName, // real name — fixes the "Me" bug so the receiver sees who actually sent it
            "receiverId"  to receiverId,
            "content"     to content,
            "messageType" to "text",
            "timestamp"   to System.currentTimeMillis(),
            "isRead"      to false,
            "isDelivered" to true
        )
        db.collection(Constants.COLLECTION_CHATS).document(chatId)
            .collection("messages").document(msgId).set(msg)

        // Keep a top-level chat-summary doc updated (used for chat-list/inbox screens later)
        db.collection(Constants.COLLECTION_CHATS).document(chatId).set(
            mapOf(
                "chatId"          to chatId,
                "lastMessage"     to content,
                "lastMessageTime" to System.currentTimeMillis(),
                "participants"    to listOf(myId, receiverId)
            )
        )
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
