package com.example.telecure.chatbot

object SymptomChecker {

    data class SymptomAnalysis(
        val possibleConditions: List<String>,
        val severity: String,
        val recommendation: String,
        val specialistToSee: String
    )

    private val symptomDatabase = mapOf(
        listOf("fever", "cough", "cold", "runny nose", "sore throat") to
                SymptomAnalysis(
                    listOf("Common Cold", "Influenza", "Upper Respiratory Infection"),
                    "Mild to Moderate",
                    "Rest, stay hydrated, and take over-the-counter fever reducers if needed.",
                    "General Physician"
                ),
        listOf("chest pain", "shortness of breath", "heart palpitations", "dizziness") to
                SymptomAnalysis(
                    listOf("Cardiac Issue", "Anxiety", "Pulmonary Embolism"),
                    "Severe - Seek Immediate Care",
                    "Please seek emergency medical attention immediately.",
                    "Cardiologist"
                ),
        listOf("headache", "migraine", "nausea", "light sensitivity", "vomiting") to
                SymptomAnalysis(
                    listOf("Migraine", "Tension Headache", "Cluster Headache"),
                    "Moderate",
                    "Rest in a dark, quiet room. Stay hydrated. Avoid screens.",
                    "Neurologist"
                ),
        listOf("rash", "itching", "skin irritation", "hives", "eczema") to
                SymptomAnalysis(
                    listOf("Allergic Reaction", "Eczema", "Contact Dermatitis"),
                    "Mild to Moderate",
                    "Avoid the triggering substance if known. Use mild, fragrance-free moisturizers.",
                    "Dermatologist"
                ),
        listOf("stomach pain", "abdominal pain", "nausea", "diarrhea", "constipation", "bloating") to
                SymptomAnalysis(
                    listOf("Gastroenteritis", "IBS", "Food Poisoning", "Appendicitis"),
                    "Moderate",
                    "Stay hydrated. Avoid spicy foods. Eat light meals.",
                    "Gastroenterologist"
                ),
        listOf("joint pain", "back pain", "muscle pain", "swelling", "stiffness") to
                SymptomAnalysis(
                    listOf("Arthritis", "Muscle Strain", "Fibromyalgia"),
                    "Mild to Moderate",
                    "Rest the affected area. Apply ice or heat. Gentle stretching may help.",
                    "Orthopedist"
                ),
        listOf("depression", "anxiety", "stress", "mood swings", "insomnia", "fatigue") to
                SymptomAnalysis(
                    listOf("Depression", "Anxiety Disorder", "Burnout"),
                    "Moderate - Mental Health Support Needed",
                    "Speak to a mental health professional. Practice self-care and mindfulness.",
                    "Psychiatrist"
                ),
        listOf("frequent urination", "burning urination", "blood in urine", "pelvic pain") to
                SymptomAnalysis(
                    listOf("Urinary Tract Infection", "Kidney Stone", "Bladder Infection"),
                    "Moderate",
                    "Drink plenty of water. Avoid caffeine and alcohol.",
                    "Urologist"
                ),
        listOf("eye pain", "blurry vision", "red eyes", "watery eyes", "eye discharge") to
                SymptomAnalysis(
                    listOf("Conjunctivitis", "Eye Strain", "Glaucoma"),
                    "Mild to Moderate",
                    "Avoid rubbing your eyes. Rest your eyes from screens.",
                    "Ophthalmologist"
                ),
        listOf("earache", "ear pain", "hearing loss", "ear discharge", "tinnitus") to
                SymptomAnalysis(
                    listOf("Ear Infection", "Otitis Media", "Tinnitus"),
                    "Moderate",
                    "Avoid inserting objects into the ear. Keep ear dry.",
                    "ENT Specialist"
                )
    )

    fun analyzeSymptoms(userInput: String): SymptomAnalysis? {
        val input = userInput.lowercase()
        var bestMatch: SymptomAnalysis? = null
        var maxMatches = 0

        for ((keywords, analysis) in symptomDatabase) {
            val matches = keywords.count { keyword -> input.contains(keyword) }
            if (matches > maxMatches) {
                maxMatches = matches
                bestMatch = analysis
            }
        }
        return if (maxMatches > 0) bestMatch else null
    }
}
