package com.example.telecure.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.telecure.adapters.PrescriptionAdapter
import com.example.telecure.databinding.ActivityPrescriptionBinding
import com.example.telecure.models.Medication
import com.example.telecure.models.Prescription
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PrescriptionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPrescriptionBinding
    private lateinit var adapter: PrescriptionAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrescriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "My Prescriptions"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = PrescriptionAdapter()
        binding.rvPrescriptions.layoutManager = LinearLayoutManager(this)
        binding.rvPrescriptions.adapter = adapter

        loadPrescriptions()
    }

    private fun loadPrescriptions() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        binding.progressBar.visibility = View.VISIBLE

        // No orderBy - sort in memory to avoid Firestore index requirement
        db.collection("prescriptions")
            .whereEqualTo("patientId", uid)
            .get()
            .addOnSuccessListener { snap ->
                binding.progressBar.visibility = View.GONE
                val list = snap.documents.mapNotNull { doc ->
                    try {
                        Prescription(
                            prescriptionId = doc.getString("prescriptionId") ?: doc.id,
                            patientId = doc.getString("patientId") ?: "",
                            doctorId = doc.getString("doctorId") ?: "",
                            doctorName = doc.getString("doctorName") ?: "",
                            patientName = doc.getString("patientName") ?: "",
                            diagnosis = doc.getString("diagnosis") ?: "",
                            instructions = doc.getString("instructions") ?: "",
                            followUpDate = doc.getString("followUpDate") ?: "",
                            createdAt = doc.getLong("createdAt") ?: 0L,
                            medications = (doc.get("medications") as? List<*>)?.mapNotNull { item ->
                                val m = item as? Map<String, Any?> ?: return@mapNotNull null
                                Medication(
                                    name = m["name"] as? String ?: "",
                                    dosage = m["dosage"] as? String ?: "",
                                    frequency = m["frequency"] as? String ?: "",
                                    duration = m["duration"] as? String ?: "",
                                    notes = m["notes"] as? String ?: ""
                                )
                            } ?: emptyList()
                        )
                    } catch (e: Exception) { null }
                }.sortedByDescending { it.createdAt } // sort in memory

                adapter.submitList(list)
                binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                binding.tvEmpty.text = "No prescriptions yet"
                binding.tvEmpty.visibility = View.VISIBLE
            }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
