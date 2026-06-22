package com.example.telecure.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.telecure.adapters.AppointmentAdapter
import com.example.telecure.databinding.ActivityMyAppointmentsBinding
import com.example.telecure.models.Appointment
import com.example.telecure.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MyAppointmentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyAppointmentsBinding
    private lateinit var adapter: AppointmentAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyAppointmentsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "My Appointments"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = AppointmentAdapter(
            onClick = { appointment ->
                // Maybe show details or chat
                if (appointment.status == "confirmed" && appointment.consultationType == "chat") {
                    val intent = Intent(this, ChatActivity::class.java)
                    intent.putExtra(Constants.EXTRA_USER_ID, appointment.doctorId)
                    intent.putExtra("receiver_name", appointment.doctorName)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Status: ${appointment.status}", Toast.LENGTH_SHORT).show()
                }
            },
            onJoin = { appointment ->
                val intent = Intent(this, VideoConsultationActivity::class.java)
                intent.putExtra(Constants.EXTRA_CHANNEL_NAME, appointment.channelName)
                startActivity(intent)
            }
        )

        binding.rvAppointments.layoutManager = LinearLayoutManager(this)
        binding.rvAppointments.adapter = adapter

        loadAppointments()
    }

    private fun loadAppointments() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        binding.progressBar.visibility = View.VISIBLE

        db.collection("appointments")
            .whereEqualTo("patientId", uid)
            .get()
            .addOnSuccessListener { snap ->
                binding.progressBar.visibility = View.GONE
                val list = snap.documents.mapNotNull { doc ->
                    try {
                        Appointment(
                            appointmentId = doc.getString("appointmentId") ?: doc.id,
                            patientId = doc.getString("patientId") ?: "",
                            patientName = doc.getString("patientName") ?: "",
                            doctorId = doc.getString("doctorId") ?: "",
                            doctorName = doc.getString("doctorName") ?: "",
                            doctorSpecialty = doc.getString("doctorSpecialty") ?: "",
                            doctorImageUrl = doc.getString("doctorImageUrl") ?: "",
                            date = doc.getString("date") ?: "",
                            timeSlot = doc.getString("timeSlot") ?: "",
                            status = doc.getString("status") ?: "pending",
                            consultationType = doc.getString("consultationType") ?: "video",
                            symptoms = doc.getString("symptoms") ?: "",
                            notes = doc.getString("notes") ?: "",
                            consultationFee = doc.getDouble("consultationFee") ?: 0.0,
                            channelName = doc.getString("channelName") ?: "",
                            createdAt = doc.getLong("createdAt") ?: 0L
                        )
                    } catch (e: Exception) { null }
                }.sortedByDescending { it.createdAt }

                adapter.submitList(list)
                binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                binding.tvEmpty.text = "Error loading appointments"
                binding.tvEmpty.visibility = View.VISIBLE
            }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
