package com.example.telecure.chatbot

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class ChatBotManager {

    data class BotMessage(
        val content: String,
        val isBot: Boolean,
        val timestamp: Long = System.currentTimeMillis()
    )

    suspend fun getResponse(userMessage: String): BotMessage {
        return withContext(Dispatchers.IO) {
            // Simulate thinking delay for realism
            delay((500..1200).random().toLong())
            val response = ChatBotResponseGenerator.generateResponse(userMessage)
            BotMessage(content = response, isBot = true)
        }
    }

    fun getWelcomeMessage(): BotMessage {
        return BotMessage(
            content = "👋 Hello! I'm **HealthBot**, your 24/7 AI health assistant.\n\n" +
                    "I can help you:\n" +
                    "🩺 Check your symptoms\n" +
                    "💡 Get health advice\n" +
                    "📅 Guide you to the right specialist\n\n" +
                    "How are you feeling today?",
            isBot = true
        )
    }
}
