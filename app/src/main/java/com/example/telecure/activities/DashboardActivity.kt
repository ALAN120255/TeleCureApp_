package com.example.telecure.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.telecure.databinding.ActivityDashboardBinding
import com.example.telecure.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private var userType = Constants.USER_TYPE_PATIENT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        loadUserAndConfigure()
    }

    override fun onResume() {
        super.onResume()
        // Re-wire clicks every resume so the userType-sensitive routing stays correct
        // even if the user just returned from another screen.
        setupClicks()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Data loading
    // ─────────────────────────────────────────────────────────────────────────

    private fun loadUserAndConfigure() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance()
            .collection(Constants.COLLECTION_USERS).document(uid).get()
            .addOnSuccessListener { doc ->
                val name  = doc.getString("name") ?: "User"
                val first = name.split(" ").firstOrNull() ?: name
                userType  = doc.getString("userType") ?: Constants.USER_TYPE_PATIENT

                binding.tvWelcome.text  = if (userType == Constants.USER_TYPE_DOCTOR)
                    "Dr. $first 👋" else "Hello, $first! 👋"
                binding.tvUserType.text = userType.replaceFirstChar { it.uppercase() }

                configureDashboard()
                loadStats(uid)
                setupClicks()
            }
    }

    /**
     * Adjust the dashboard layout depending on whether the logged-in user is a
     * patient or a doctor.
     *
     * Patient view  → shows "Find Doctor" card normally.
     * Doctor view   → replaces "Find Doctor" label with "My Patients" (same card,
     *                 different destination in setupClicks).
     */
    private fun configureDashboard() {
        if (userType == Constants.USER_TYPE_DOCTOR) {
            binding.tvFindDoctorLabel.text = "My Patients"
        } else {
            binding.cardFindDoctor.visibility = View.VISIBLE
            binding.tvFindDoctorLabel.text    = "Find Doctor"
        }
    }

    private fun loadStats(uid: String) {
        val db = FirebaseFirestore.getInstance()

        // Appointment count — doctors filter by doctorId, patients by patientId
        val apptField = if (userType == Constants.USER_TYPE_DOCTOR) "doctorId" else "patientId"
        db.collection(Constants.COLLECTION_APPOINTMENTS)
            .whereEqualTo(apptField, uid)
            .get()
            .addOnSuccessListener { snap ->
                binding.tvAppointmentCount.text = snap.size().toString()
            }

        // Prescriptions & records are patient-only stats
        if (userType == Constants.USER_TYPE_PATIENT) {
            db.collection(Constants.COLLECTION_PRESCRIPTIONS)
                .whereEqualTo("patientId", uid)
                .get()
                .addOnSuccessListener { snap ->
                    binding.tvPrescriptionCount.text = snap.size().toString()
                }
            db.collection(Constants.COLLECTION_MEDICAL_RECORDS)
                .whereEqualTo("patientId", uid)
                .get()
                .addOnSuccessListener { snap ->
                    binding.tvRecordCount.text = snap.size().toString()
                }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Navigation
    // ─────────────────────────────────────────────────────────────────────────

    private fun go(cls: Class<*>) = startActivity(Intent(this, cls))

    private fun setupClicks() {
        // "Find Doctor" card: patients go to doctor list; doctors go to their appointments
        binding.cardFindDoctor.setOnClickListener {
            if (userType == Constants.USER_TYPE_DOCTOR) go(BookAppointmentActivity::class.java)
            else go(DoctorListActivity::class.java)
        }

        binding.cardAppointments.setOnClickListener   { go(BookAppointmentActivity::class.java) }
        binding.cardChat.setOnClickListener           { go(ChatActivity::class.java) }
        binding.cardChatBot.setOnClickListener        { go(ChatBotActivity::class.java) }
        binding.cardMedicalRecords.setOnClickListener { go(MedicalRecordsActivity::class.java) }
        binding.cardPrescriptions.setOnClickListener  { go(PrescriptionActivity::class.java) }
        binding.cardVideoCall.setOnClickListener      { go(VideoConsultationActivity::class.java) }
        binding.ivNotifications.setOnClickListener    { go(NotificationsActivity::class.java) }
        binding.ivProfilePic.setOnClickListener       { go(ProfileActivity::class.java) }
    }
}
