package com.example.telecure.notifications

import com.example.telecure.repository.UserRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TeleCureFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val title = remoteMessage.notification?.title ?: remoteMessage.data["title"] ?: "TeleCure"
        val body = remoteMessage.notification?.body ?: remoteMessage.data["body"] ?: ""
        if (body.isNotEmpty()) {
            NotificationHelper.showNotification(this, title, body)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val repo = UserRepository()
        val uid = repo.getCurrentUserId()
        if (!uid.isNullOrEmpty()) {
            CoroutineScope(Dispatchers.IO).launch {
                repo.updateFcmToken(uid, token)
            }
        }
    }
}
