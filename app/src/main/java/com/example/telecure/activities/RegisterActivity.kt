package com.example.telecure.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.telecure.databinding.ActivityRegisterBinding
import com.example.telecure.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Specialty spinner — only shown when Doctor is selected
        val specialtyAdapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, Constants.SPECIALTIES
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        binding.spinnerSpecialty.adapter = specialtyAdapter

        // Show / hide doctor-only fields
        binding.rgUserType.setOnCheckedChangeListener { _, checkedId ->
            binding.layoutDoctorFields.visibility =
                if (checkedId == binding.rbDoctor.id) View.VISIBLE else View.GONE
        }

        binding.btnRegister.setOnClickListener { attemptRegister() }
        binding.tvLogin.setOnClickListener { finish() }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Validation & dispatch
    // ─────────────────────────────────────────────────────────────────────────

    private fun attemptRegister() {
        val name     = binding.etName.text.toString().trim()
        val email    = binding.etEmail.text.toString().trim()
        val phone    = binding.etPhone.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirm  = binding.etConfirmPassword.text.toString().trim()
        val isDoctor = binding.rgUserType.checkedRadioButtonId == binding.rbDoctor.id

        if (name.isEmpty())      { binding.etName.error = "Enter name";               return }
        if (email.isEmpty())     { binding.etEmail.error = "Enter email";              return }
        if (phone.isEmpty())     { binding.etPhone.error = "Enter phone";              return }
        if (password.length < 8) { binding.etPassword.error = "Min 8 characters";     return }
        if (password != confirm) { binding.etConfirmPassword.error = "Passwords don't match"; return }

        if (isDoctor) {
            if (binding.etQualification.text.toString().isBlank()) {
                binding.etQualification.error = "Enter qualification"; return
            }
            if (binding.etHospital.text.toString().isBlank()) {
                binding.etHospital.error = "Enter hospital / clinic name"; return
            }
        }

        setLoading(true)

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: run { setLoading(false); return@addOnSuccessListener }
                if (isDoctor) saveDoctorProfiles(uid, name, email, phone)
                else          savePatientProfile(uid, name, email, phone)
            }
            .addOnFailureListener { e ->
                setLoading(false)
                Toast.makeText(this, "Registration failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Firestore writes
    // ─────────────────────────────────────────────────────────────────────────

    private fun savePatientProfile(uid: String, name: String, email: String, phone: String) {
        val data = hashMapOf(
            "uid"            to uid,
            "name"           to name,
            "email"          to email,
            "phone"          to phone,
            "userType"       to Constants.USER_TYPE_PATIENT,
            "profileImageUrl" to "",
            "fcmToken"       to "",
            "createdAt"      to System.currentTimeMillis()
        )
        db.collection(Constants.COLLECTION_USERS).document(uid).set(data)
            .addOnSuccessListener { onRegistered(name) }
            .addOnFailureListener { e -> onSaveError(e) }
    }

    /**
     * Doctors get two documents:
     *   users/{uid}   — used for auth, fcmToken, userType checks everywhere in the app
     *   doctors/{uid} — used for the doctor-list screen and appointment booking
     *
     * Both documents use the same uid as their document ID so lookups are O(1).
     */
    private fun saveDoctorProfiles(uid: String, name: String, email: String, phone: String) {
        val specialty     = binding.spinnerSpecialty.selectedItem?.toString() ?: "General Physician"
        val qualification = binding.etQualification.text.toString().trim()
        val hospital      = binding.etHospital.text.toString().trim()
        val fee           = binding.etConsultationFee.text.toString().trim().toDoubleOrNull() ?: 0.0

        val userData = hashMapOf(
            "uid"            to uid,
            "name"           to name,
            "email"          to email,
            "phone"          to phone,
            "userType"       to Constants.USER_TYPE_DOCTOR,
            "profileImageUrl" to "",
            "fcmToken"       to "",
            "createdAt"      to System.currentTimeMillis()
        )

        val doctorData = hashMapOf(
            "uid"             to uid,
            "name"            to name,
            "email"           to email,
            "phone"           to phone,
            "specialty"       to specialty,
            "qualification"   to qualification,
            "hospital"        to hospital,
            "consultationFee" to fee,
            "experience"      to 0,
            "rating"          to 0.0,
            "reviewCount"     to 0,
            "profileImageUrl" to "",
            "about"           to "",
            "isAvailable"     to true,
            "fcmToken"        to "",
            "availableDays"   to listOf("Monday","Tuesday","Wednesday","Thursday","Friday"),
            "languages"       to listOf("English"),
            "createdAt"       to System.currentTimeMillis()
        )

        db.collection(Constants.COLLECTION_USERS).document(uid).set(userData)
            .addOnSuccessListener {
                db.collection(Constants.COLLECTION_DOCTORS).document(uid).set(doctorData)
                    .addOnSuccessListener { onRegistered(name) }
                    .addOnFailureListener { e -> onSaveError(e) }
            }
            .addOnFailureListener { e -> onSaveError(e) }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private fun onRegistered(name: String) {
        setLoading(false)
        Toast.makeText(this, "Welcome, $name!", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, DashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
    }

    private fun onSaveError(e: Exception) {
        setLoading(false)
        Toast.makeText(this, "Error saving profile: ${e.message}", Toast.LENGTH_LONG).show()
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled  = !loading
    }
}
