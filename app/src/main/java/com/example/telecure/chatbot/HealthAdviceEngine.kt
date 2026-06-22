package com.example.telecure.chatbot

object HealthAdviceEngine {

    data class HealthAdvice(
        val topic: String,
        val advice: String,
        val tips: List<String>
    )

    private val adviceDatabase = mapOf(
        listOf("diet", "nutrition", "food", "eating", "weight", "obesity") to HealthAdvice(
            "Nutrition & Diet",
            "A balanced diet is the foundation of good health.",
            listOf(
                "Eat 5 portions of fruits and vegetables daily",
                "Stay hydrated – aim for 8 glasses of water per day",
                "Limit processed foods, sugar, and saturated fats",
                "Include lean proteins: chicken, fish, legumes",
                "Don't skip breakfast – it kickstarts your metabolism"
            )
        ),
        listOf("exercise", "workout", "fitness", "physical activity", "gym") to HealthAdvice(
            "Exercise & Fitness",
            "Regular physical activity improves both physical and mental health.",
            listOf(
                "Aim for at least 150 minutes of moderate exercise per week",
                "Include both cardio and strength training",
                "Take short walks every hour if you have a desk job",
                "Warm up before and cool down after exercise",
                "Stay consistent – small steps lead to big results"
            )
        ),
        listOf("sleep", "insomnia", "tired", "fatigue", "rest") to HealthAdvice(
            "Sleep Hygiene",
            "Quality sleep is essential for your body's recovery and mental clarity.",
            listOf(
                "Aim for 7–9 hours of sleep per night",
                "Maintain a consistent sleep schedule",
                "Avoid screens at least 1 hour before bed",
                "Keep your bedroom cool, dark, and quiet",
                "Limit caffeine after 2 PM"
            )
        ),
        listOf("stress", "mental health", "anxiety", "depression", "meditation") to HealthAdvice(
            "Mental Wellness",
            "Mental health is just as important as physical health.",
            listOf(
                "Practice mindfulness or meditation for 10 minutes daily",
                "Talk to someone you trust about your feelings",
                "Engage in hobbies you enjoy",
                "Take regular breaks from work",
                "Seek professional help when needed – it's a sign of strength"
            )
        ),
        listOf("diabetes", "blood sugar", "glucose", "insulin") to HealthAdvice(
            "Diabetes Management",
            "Managing blood sugar through lifestyle is crucial for diabetic health.",
            listOf(
                "Monitor your blood sugar regularly",
                "Follow your prescribed medication schedule",
                "Choose low-glycemic index foods",
                "Exercise regularly to improve insulin sensitivity",
                "Schedule regular check-ups with your endocrinologist"
            )
        ),
        listOf("blood pressure", "hypertension", "heart", "cardiovascular") to HealthAdvice(
            "Heart Health",
            "A heart-healthy lifestyle can significantly reduce your risk of cardiovascular disease.",
            listOf(
                "Reduce sodium intake to less than 2,300 mg/day",
                "Exercise regularly – even 30-minute walks help",
                "Quit smoking and limit alcohol",
                "Manage stress through relaxation techniques",
                "Monitor your blood pressure at home regularly"
            )
        ),
        listOf("immunity", "immune system", "vitamins", "supplements") to HealthAdvice(
            "Immunity Boost",
            "A strong immune system is your body's first line of defense.",
            listOf(
                "Eat foods rich in Vitamin C, D, and Zinc",
                "Get adequate sleep – your immune system repairs during rest",
                "Stay physically active",
                "Avoid smoking and excessive alcohol",
                "Stay up to date on vaccinations"
            )
        )
    )

    fun getAdvice(userInput: String): HealthAdvice? {
        val input = userInput.lowercase()
        var bestMatch: HealthAdvice? = null
        var maxMatches = 0

        for ((keywords, advice) in adviceDatabase) {
            val matches = keywords.count { keyword -> input.contains(keyword) }
            if (matches > maxMatches) {
                maxMatches = matches
                bestMatch = advice
            }
        }
        return if (maxMatches > 0) bestMatch else null
    }
}
