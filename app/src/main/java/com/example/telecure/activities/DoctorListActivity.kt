package com.example.telecure.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.telecure.adapters.DoctorAdapter
import com.example.telecure.databinding.ActivityDoctorListBinding
import com.example.telecure.models.Doctor
import com.example.telecure.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore

class DoctorListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDoctorListBinding
    private lateinit var adapter: DoctorAdapter
    private val allDoctors = mutableListOf<Doctor>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Find a Doctor"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // When doctor card or Book button is tapped -> go to BookAppointmentActivity
        adapter = DoctorAdapter { doctor ->
            val intent = Intent(this, BookAppointmentActivity::class.java)
            intent.putExtra(Constants.EXTRA_DOCTOR_ID, doctor.uid)
            startActivity(intent)
        }

        binding.rvDoctors.layoutManager = LinearLayoutManager(this)
        binding.rvDoctors.adapter = adapter

        setupSearch()
        setupFilter()
        loadDoctors()
    }

    private fun loadDoctors(specialty: String? = null) {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        val query = if (!specialty.isNullOrEmpty())
            db.collection("doctors").whereEqualTo("specialty", specialty)
        else
            db.collection("doctors")

        query.get()
            .addOnSuccessListener { snap ->
                binding.progressBar.visibility = View.GONE
                allDoctors.clear()
                snap.documents.forEach { doc ->
                    try {
                        val d = Doctor(
                            uid = doc.getString("uid") ?: doc.id,
                            name = doc.getString("name") ?: "",
                            email = doc.getString("email") ?: "",
                            phone = doc.getString("phone") ?: "",
                            specialty = doc.getString("specialty") ?: "",
                            qualification = doc.getString("qualification") ?: "",
                            experience = (doc.getLong("experience") ?: 0L).toInt(),
                            rating = (doc.getDouble("rating") ?: 0.0).toFloat(),
                            reviewCount = (doc.getLong("reviewCount") ?: 0L).toInt(),
                            consultationFee = doc.getDouble("consultationFee") ?: 0.0,
                            profileImageUrl = doc.getString("profileImageUrl") ?: "",
                            about = doc.getString("about") ?: "",
                            hospital = doc.getString("hospital") ?: "",
                            isAvailable = doc.getBoolean("isAvailable") ?: true
                        )
                        if (d.name.isNotEmpty()) allDoctors.add(d)
                    } catch (e: Exception) { /* skip malformed doc */ }
                }

                adapter.submitList(allDoctors.toList())

                if (allDoctors.isEmpty()) {
                    binding.tvEmpty.text = if (!specialty.isNullOrEmpty())
                        "No $specialty doctors found.\nTry a different specialty."
                    else
                        "No doctors found in Firebase.\n\nPlease add doctors to Firestore.\nSee firebase_seed_doctors.txt file for instructions."
                    binding.tvEmpty.visibility = View.VISIBLE
                } else {
                    binding.tvEmpty.visibility = View.GONE
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                binding.tvEmpty.text = "Could not load doctors.\nCheck internet connection."
                binding.tvEmpty.visibility = View.VISIBLE
            }
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(
            object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?) = false
                override fun onQueryTextChange(q: String?): Boolean {
                    val filtered = if (q.isNullOrEmpty()) allDoctors
                    else allDoctors.filter {
                        it.name.contains(q, ignoreCase = true) ||
                        it.specialty.contains(q, ignoreCase = true) ||
                        it.hospital.contains(q, ignoreCase = true)
                    }
                    adapter.submitList(filtered)
                    binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
                    return true
                }
            }
        )
    }

    private fun setupFilter() {
        val items = mutableListOf("All Specialties") + Constants.SPECIALTIES
        binding.spinnerSpecialty.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, items
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        binding.spinnerSpecialty.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                    loadDoctors(if (pos == 0) null else items[pos])
                }
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
