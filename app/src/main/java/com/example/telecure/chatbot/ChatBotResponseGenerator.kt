package com.example.telecure.chatbot

object ChatBotResponseGenerator {

    fun generateResponse(userMessage: String): String {
        val input = userMessage.lowercase().trim()

        // Greetings
        if (input.matches(Regex("(hi|hello|hey|good morning|good afternoon|good evening|howdy|greetings).*"))) {
            return "Hello! 👋 I'm HealthBot, your personal AI health assistant. I can help you with:\n\n" +
                    "🩺 Symptom checking\n" +
                    "💊 Health advice & tips\n" +
                    "📅 Appointment guidance\n" +
                    "🥗 Diet & wellness tips\n\n" +
                    "How can I assist you today?"
        }

        // How are you
        if (input.contains("how are you") || input.contains("how r u")) {
            return "I'm functioning perfectly and ready to help you! 😊\n\nYour health is my priority. What can I do for you today?"
        }

        // Appointment related
        if (input.contains("appointment") || input.contains("book") || input.contains("schedule") || input.contains("doctor")) {
            return "📅 **Booking an Appointment**\n\nHere's how to book a consultation:\n\n" +
                    "1. Go to 'Find Doctor' from the dashboard\n" +
                    "2. Browse or search by specialty\n" +
                    "3. Select your preferred doctor\n" +
                    "4. Choose a date and time slot\n" +
                    "5. Confirm your booking\n\n" +
                    "Would you like me to recommend a specialist based on your symptoms? 🩺"
        }

        // Emergency
        if (input.contains("emergency") || input.contains("911") || input.contains("urgent")) {
            return "🚨 **EMERGENCY ALERT**\n\n" +
                    "If this is a life-threatening emergency, please:\n\n" +
                    "📞 Call emergency services immediately (10177 / 112)\n" +
                    "🏥 Go to the nearest emergency room\n" +
                    "👤 Alert someone near you\n\n" +
                    "Do NOT delay seeking emergency care. Your safety comes first!"
        }

        // Symptom checking
        if (input.contains("symptom") || input.contains("feeling") || input.contains("pain") ||
            input.contains("sick") || input.contains("hurt") || input.contains("suffer")) {
            val analysis = SymptomChecker.analyzeSymptoms(input)
            return if (analysis != null) {
                buildSymptomResponse(analysis)
            } else {
                "I understand you're not feeling well. Could you describe your symptoms in more detail? " +
                        "For example:\n\n• Where is the pain/discomfort?\n• How long have you had these symptoms?\n• Any other accompanying symptoms?\n\n" +
                        "⚠️ Remember: I'm an AI assistant. Always consult a real doctor for medical advice."
            }
        }

        // Health advice
        val advice = HealthAdviceEngine.getAdvice(input)
        if (advice != null) {
            return buildAdviceResponse(advice)
        }

        // Medicine / medication
        if (input.contains("medicine") || input.contains("medication") || input.contains("drug") || input.contains("prescription")) {
            return "💊 **Medication Guidance**\n\n" +
                    "⚠️ I'm unable to prescribe medications as I'm an AI assistant.\n\n" +
                    "For medication needs:\n" +
                    "• Book a consultation with one of our licensed doctors\n" +
                    "• Your doctor can issue an electronic prescription\n" +
                    "• View your prescriptions in the Prescriptions section\n\n" +
                    "**Never self-medicate without professional advice!**"
        }

        // Goodbye
        if (input.matches(Regex("(bye|goodbye|see you|thanks|thank you|exit).*"))) {
            return "Take care and stay healthy! 💚\n\n" +
                    "Remember:\n• 🥗 Eat balanced meals\n• 💧 Stay hydrated\n• 😴 Get enough sleep\n• 🏃 Stay active\n\n" +
                    "I'm always here if you need me! 👋"
        }

        // Default response
        return "I'm here to help with your health queries! 🏥\n\n" +
                "You can ask me about:\n" +
                "• 🤒 Symptoms you're experiencing\n" +
                "• 💊 Health & wellness advice\n" +
                "• 🥗 Diet and nutrition tips\n" +
                "• 🧘 Mental health & stress\n" +
                "• 📅 Booking appointments\n\n" +
                "What would you like to know?"
    }

    private fun buildSymptomResponse(analysis: SymptomChecker.SymptomAnalysis): String {
        val sb = StringBuilder()
        sb.append("🔍 **Symptom Analysis**\n\n")
        sb.append("**Possible Conditions:**\n")
        analysis.possibleConditions.forEachIndexed { i, c -> sb.append("${i + 1}. $c\n") }
        sb.append("\n⚠️ **Severity:** ${analysis.severity}\n\n")
        sb.append("**Recommendation:**\n${analysis.recommendation}\n\n")
        sb.append("👨‍⚕️ **Suggested Specialist:** ${analysis.specialistToSee}\n\n")
        sb.append("_Disclaimer: This is an AI-based preliminary assessment. Please consult a qualified doctor for accurate diagnosis._")
        return sb.toString()
    }

    private fun buildAdviceResponse(advice: HealthAdviceEngine.HealthAdvice): String {
        val sb = StringBuilder()
        sb.append("💡 **${advice.topic}**\n\n")
        sb.append("${advice.advice}\n\n")
        sb.append("**Key Tips:**\n")
        advice.tips.forEach { tip -> sb.append("✅ $tip\n") }
        return sb.toString()
    }
}
