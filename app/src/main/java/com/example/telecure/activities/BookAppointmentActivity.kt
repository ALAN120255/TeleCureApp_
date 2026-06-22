package com.example.telecure.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.telecure.R
import com.example.telecure.adapters.AppointmentAdapter
import com.example.telecure.databinding.ActivityBookAppointmentBinding
import com.example.telecure.models.Appointment
import com.example.telecure.utils.Constants
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Dual-mode activity:
 *
 *  MODE A — Booking form   intent carries EXTRA_DOCTOR_ID
 *            Shown to patients who tap "Book Now" from the doctor list.
 *            Shows doctor card + booking form.
 *
 *  MODE B — Appointments list   no EXTRA_DOCTOR_ID in intent
 *            Opened from Dashboard "Appointments" card.
 *            Reads userType from Firestore and:
 *              • Patient → lists their bookings (patientId == uid)
 *              • Doctor  → lists bookings for them (doctorId == uid)
 *                          with Accept / Reject buttons on each pending item
 */
class BookAppointmentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookAppointmentBinding
    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // ── booking-form state ──────────────────────────────────────────────────
    private var selectedDate     = ""
    private var selectedTimeSlot = ""
    private var doctorData: Map<String, Any>? = null
    private var resolvedDoctorId = ""

    private val timeSlots = listOf(
        "09:00 AM","09:30 AM","10:00 AM","10:30 AM",
        "11:00 AM","11:30 AM","12:00 PM","12:30 PM",
        "02:00 PM","02:30 PM","03:00 PM","03:30 PM",
        "04:00 PM","04:30 PM","05:00 PM"
    )

    // ── list state ──────────────────────────────────────────────────────────
    private lateinit var appointmentsAdapter: AppointmentAdapter

    // ───────────────────────────────────────────────────────────────────────
    // Lifecycle
    // ───────────────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookAppointmentBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val doctorId = intent.getStringExtra(Constants.EXTRA_DOCTOR_ID)
        if (doctorId.isNullOrEmpty()) {
            showAppointmentsList()
        } else {
            showBookingForm(doctorId)
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    // ═══════════════════════════════════════════════════════════════════════
    // MODE B — Appointments list
    // ═══════════════════════════════════════════════════════════════════════

    private fun showAppointmentsList() {
        supportActionBar?.title = "My Appointments"

        // Hide the booking-form UI
        binding.layoutDoctorCard.visibility = View.GONE
        binding.layoutBookingForm.visibility = View.GONE
        binding.rvAppointments.visibility    = View.VISIBLE

        val uid = auth.currentUser?.uid ?: run {
            showEmpty("Please log in to view your appointments.")
            return
        }

        setProgress(true)

        // Read userType first — one extra Firestore call but keeps logic clean
        db.collection(Constants.COLLECTION_USERS).document(uid).get()
            .addOnSuccessListener { userDoc ->
                val userType = userDoc.getString("userType") ?: Constants.USER_TYPE_PATIENT
                buildAdapter(userType, uid)
                loadAppointments(userType, uid)
            }
            .addOnFailureListener {
                // If the user-doc read fails, assume patient and try anyway
                buildAdapter(Constants.USER_TYPE_PATIENT, uid)
                loadAppointments(Constants.USER_TYPE_PATIENT, uid)
            }
    }

    private fun buildAdapter(userType: String, myUid: String) {
        appointmentsAdapter = AppointmentAdapter(
            currentUserType = userType,
            onChat = { appt -> openChat(appt, userType) },
            onJoin = { appt -> joinVideoCall(appt) },
            onAccept = { appt ->
                if (userType == Constants.USER_TYPE_DOCTOR) updateAppointmentStatus(appt, "confirmed")
            },
            onReject = { appt ->
                if (userType == Constants.USER_TYPE_DOCTOR) updateAppointmentStatus(appt, "cancelled")
            },
            onClick = { appt -> openChat(appt, userType) }
        )
        binding.rvAppointments.layoutManager = LinearLayoutManager(this)
        binding.rvAppointments.adapter = appointmentsAdapter
    }

    private fun loadAppointments(userType: String, uid: String) {
        // Doctors filter by doctorId; patients by patientId — no composite index needed
        val field = if (userType == Constants.USER_TYPE_DOCTOR) "doctorId" else "patientId"

        db.collection(Constants.COLLECTION_APPOINTMENTS)
            .whereEqualTo(field, uid)
            .get()
            .addOnSuccessListener { snap ->
                setProgress(false)
                val list = snap.documents.mapNotNull { parseAppointment(it) }
                    .sortedByDescending { it.createdAt }
                appointmentsAdapter.submitList(list)
                if (list.isEmpty()) {
                    val msg = if (userType == Constants.USER_TYPE_DOCTOR)
                        "No appointments yet.\nYour appointments will appear here once patients book with you."
                    else
                        "No appointments yet.\nTap 'Find Doctor' on the dashboard to book one."
                    showEmpty(msg)
                } else {
                    hideEmpty()
                }
            }
            .addOnFailureListener { e ->
                setProgress(false)
                showEmpty("Could not load appointments: ${e.message}")
            }
    }

    /** Doctor accepts or rejects a pending appointment. */
    private fun updateAppointmentStatus(appt: Appointment, newStatus: String) {
        db.collection(Constants.COLLECTION_APPOINTMENTS)
            .document(appt.appointmentId)
            .update(
                "status", newStatus,
                "updatedAt", System.currentTimeMillis()
            )
            .addOnSuccessListener {
                val label = if (newStatus == "confirmed") "confirmed ✅" else "rejected ❌"
                Toast.makeText(this, "Appointment $label", Toast.LENGTH_SHORT).show()
                // Refresh list
                val uid = auth.currentUser?.uid ?: return@addOnSuccessListener
                db.collection(Constants.COLLECTION_USERS).document(uid).get()
                    .addOnSuccessListener { doc ->
                        val userType = doc.getString("userType") ?: Constants.USER_TYPE_DOCTOR
                        loadAppointments(userType, uid)
                    }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // MODE A — Booking form
    // ═══════════════════════════════════════════════════════════════════════

    private fun showBookingForm(doctorId: String) {
        supportActionBar?.title = "Book Appointment"

        // Hide the list UI
        binding.rvAppointments.visibility    = View.GONE
        binding.tvNoAppointments.visibility  = View.GONE

        setupTimeSlotSpinner()
        setupDatePicker()
        loadDoctor(doctorId)
        binding.btnBook.setOnClickListener { bookAppointment() }
    }

    private fun setupTimeSlotSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, timeSlots)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTimeSlot.adapter = adapter
    }

    private fun setupDatePicker() {
        binding.etDate.setOnClickListener {
            try {
                val constraints = CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointForward.now()).build()
                val picker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select Appointment Date")
                    .setCalendarConstraints(constraints)
                    .build()
                picker.addOnPositiveButtonClickListener { ms ->
                    selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(ms))
                    binding.etDate.setText(
                        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ms))
                    )
                }
                picker.show(supportFragmentManager, "date_picker")
            } catch (e: Exception) {
                Toast.makeText(this, "Date picker error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadDoctor(doctorId: String) {
        setProgress(true)
        db.collection(Constants.COLLECTION_DOCTORS).document(doctorId).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    bindDoctorCard(doc)
                } else {
                    // Fall back to uid-field query (covers auto-generated doc IDs from seeding)
                    db.collection(Constants.COLLECTION_DOCTORS)
                        .whereEqualTo("uid", doctorId).limit(1).get()
                        .addOnSuccessListener { q ->
                            val match = q.documents.firstOrNull()
                            if (match != null) bindDoctorCard(match)
                            else { setProgress(false); Toast.makeText(this, "Doctor not found", Toast.LENGTH_SHORT).show(); finish() }
                        }
                        .addOnFailureListener { e ->
                            setProgress(false)
                            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            finish()
                        }
                }
            }
            .addOnFailureListener { e ->
                setProgress(false)
                Toast.makeText(this, "Error loading doctor: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun bindDoctorCard(doc: DocumentSnapshot) {
        setProgress(false)
        doctorData       = doc.data
        resolvedDoctorId = doc.getString("uid") ?: doc.id

        binding.layoutDoctorCard.visibility = View.VISIBLE
        binding.layoutBookingForm.visibility = View.VISIBLE
        binding.tvDoctorName.text  = "Dr. ${doc.getString("name") ?: ""}"
        binding.tvSpecialty.text   = doc.getString("specialty") ?: ""
        binding.tvExperience.text  = "${doc.getLong("experience") ?: 0} years experience"
        binding.tvFee.text         = "R${doc.getDouble("consultationFee") ?: 0.0}"
        binding.tvRating.rating    = (doc.getDouble("rating") ?: 0.0).toFloat()

        val img = doc.getString("profileImageUrl") ?: ""
        if (img.isNotEmpty()) {
            Glide.with(this).load(img).placeholder(R.drawable.ic_doctor).into(binding.ivDoctor)
        }
    }

    private fun bookAppointment() {
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show(); return
        }
        val doctor = doctorData ?: run {
            Toast.makeText(this, "Doctor data not ready yet", Toast.LENGTH_SHORT).show(); return
        }
        val user = auth.currentUser ?: run {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show(); return
        }

        val pos = binding.spinnerTimeSlot.selectedItemPosition
        selectedTimeSlot = if (pos in timeSlots.indices) timeSlots[pos] else timeSlots[0]
        val type = if (binding.rgConsultationType.checkedRadioButtonId == binding.rbVideo.id)
            "video" else "chat"

        binding.btnBook.isEnabled = false
        setProgress(true)

        // Fetch patient name from Firestore; fall back to auth email if unavailable
        db.collection(Constants.COLLECTION_USERS).document(user.uid).get()
            .addOnCompleteListener { task ->
                val patientName = task.result?.getString("name") ?: user.email ?: "Patient"
                saveAppointment(patientName, user.uid, doctor, type)
            }
    }

    private fun saveAppointment(
        patientName: String,
        patientId:   String,
        doctor:      Map<String, Any>,
        type:        String
    ) {
        val id  = UUID.randomUUID().toString()
        val fee = (doctor["consultationFee"] as? Number)?.toDouble() ?: 0.0

        val appt = hashMapOf(
            "appointmentId"    to id,
            "patientId"        to patientId,
            "patientName"      to patientName,
            "doctorId"         to resolvedDoctorId,
            "doctorName"       to (doctor["name"]            as? String ?: ""),
            "doctorSpecialty"  to (doctor["specialty"]       as? String ?: ""),
            "doctorImageUrl"   to (doctor["profileImageUrl"] as? String ?: ""),
            "date"             to selectedDate,
            "timeSlot"         to selectedTimeSlot,
            "status"           to Constants.STATUS_PENDING,
            "consultationType" to type,
            "symptoms"         to binding.etSymptoms.text.toString().trim(),
            "notes"            to binding.etNotes.text.toString().trim(),
            "consultationFee"  to fee,
            "channelName"      to "telecure_$id",
            "createdAt"        to System.currentTimeMillis(),
            "updatedAt"        to System.currentTimeMillis()
        )

        db.collection(Constants.COLLECTION_APPOINTMENTS).document(id).set(appt)
            .addOnSuccessListener {
                setProgress(false)
                binding.btnBook.isEnabled = true
                Toast.makeText(
                    this,
                    "✅ Appointment booked!\n\n$selectedDate at $selectedTimeSlot",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
            .addOnFailureListener { e ->
                setProgress(false)
                binding.btnBook.isEnabled = true
                Toast.makeText(this, "Booking failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Shared helpers
    // ═══════════════════════════════════════════════════════════════════════

    /** Open ChatActivity with the correct receiver depending on who is logged in. */
    private fun openChat(appt: Appointment, currentUserType: String) {
        val (receiverId, receiverName) = if (currentUserType == Constants.USER_TYPE_DOCTOR) {
            Pair(appt.patientId, appt.patientName.ifEmpty { "Patient" })
        } else {
            Pair(appt.doctorId, "Dr. ${appt.doctorName}")
        }
        if (receiverId.isEmpty()) {
            Toast.makeText(this, "Chat unavailable — other party not found", Toast.LENGTH_SHORT).show()
            return
        }
        startActivity(Intent(this, ChatActivity::class.java).apply {
            putExtra(Constants.EXTRA_USER_ID, receiverId)
            putExtra("receiver_name", receiverName)
        })
    }

    private fun joinVideoCall(appt: Appointment) {
        val channel = appt.channelName.ifEmpty { "telecure_${appt.appointmentId}" }
        startActivity(Intent(this, VideoConsultationActivity::class.java).apply {
            putExtra(Constants.EXTRA_CHANNEL_NAME, channel)
        })
    }

    private fun parseAppointment(doc: DocumentSnapshot): Appointment? = try {
        Appointment(
            appointmentId   = doc.getString("appointmentId")    ?: doc.id,
            patientId       = doc.getString("patientId")        ?: "",
            patientName     = doc.getString("patientName")      ?: "",
            doctorId        = doc.getString("doctorId")         ?: "",
            doctorName      = doc.getString("doctorName")       ?: "",
            doctorSpecialty = doc.getString("doctorSpecialty")  ?: "",
            doctorImageUrl  = doc.getString("doctorImageUrl")   ?: "",
            date            = doc.getString("date")             ?: "",
            timeSlot        = doc.getString("timeSlot")         ?: "",
            status          = doc.getString("status")           ?: Constants.STATUS_PENDING,
            consultationType= doc.getString("consultationType") ?: "video",
            symptoms        = doc.getString("symptoms")         ?: "",
            notes           = doc.getString("notes")            ?: "",
            channelName     = doc.getString("channelName")      ?: "",
            consultationFee = (doc.get("consultationFee") as? Number)?.toDouble() ?: 0.0,
            createdAt       = doc.getLong("createdAt")          ?: 0L
        )
    } catch (e: Exception) { null }

    private fun setProgress(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun showEmpty(msg: String) {
        binding.tvNoAppointments.text       = msg
        binding.tvNoAppointments.visibility = View.VISIBLE
    }

    private fun hideEmpty() {
        binding.tvNoAppointments.visibility = View.GONE
    }
}
