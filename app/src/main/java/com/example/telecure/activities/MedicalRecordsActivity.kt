package com.example.telecure.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.telecure.adapters.MedicalRecordAdapter
import com.example.telecure.databinding.ActivityMedicalRecordsBinding
import com.example.telecure.models.MedicalRecord
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class MedicalRecordsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMedicalRecordsBinding
    private lateinit var adapter: MedicalRecordAdapter
    private val db = FirebaseFirestore.getInstance()
    private var selectedUri: Uri? = null

    private val filePicker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedUri = result.data?.data
            binding.tvSelectedFile.text = "File selected ✓"
            binding.tvSelectedFile.visibility = View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMedicalRecordsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Medical Records"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = MedicalRecordAdapter { record ->
            if (record.fileUrl.isNotEmpty()) {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(record.fileUrl)))
                } catch (e: Exception) {
                    Toast.makeText(this, "Cannot open file", Toast.LENGTH_SHORT).show()
                }
            }
        }
        binding.rvRecords.layoutManager = LinearLayoutManager(this)
        binding.rvRecords.adapter = adapter

        val types = listOf("Lab Report","X-Ray","MRI Scan","CT Scan","ECG","Blood Test","Other")
        binding.spinnerRecordType.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, types
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        binding.fabAddRecord.setOnClickListener {
            binding.layoutUpload.visibility =
                if (binding.layoutUpload.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        binding.btnSelectFile.setOnClickListener {
            filePicker.launch(Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/pdf", "image/*"))
            })
        }

        binding.btnUpload.setOnClickListener { uploadRecord() }

        loadRecords()
    }

    private fun loadRecords() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        binding.progressBar.visibility = View.VISIBLE

        // No orderBy - sort in memory to avoid Firestore index requirement
        db.collection("medical_records")
            .whereEqualTo("patientId", uid)
            .get()
            .addOnSuccessListener { snap ->
                binding.progressBar.visibility = View.GONE
                val list = snap.documents.mapNotNull { doc ->
                    try {
                        MedicalRecord(
                            recordId = doc.getString("recordId") ?: doc.id,
                            patientId = doc.getString("patientId") ?: "",
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            recordType = doc.getString("recordType") ?: "",
                            fileUrl = doc.getString("fileUrl") ?: "",
                            fileName = doc.getString("fileName") ?: "",
                            uploadedAt = doc.getLong("uploadedAt") ?: 0L
                        )
                    } catch (e: Exception) { null }
                }.sortedByDescending { it.uploadedAt } // sort in memory

                adapter.submitList(list)
                binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                binding.tvEmpty.text = "No records yet. Tap + to add one."
                binding.tvEmpty.visibility = View.VISIBLE
            }
    }

    private fun uploadRecord() {
        val title = binding.etTitle.text.toString().trim()
        if (title.isEmpty()) { binding.etTitle.error = "Enter a title"; return }
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val type = binding.spinnerRecordType.selectedItem.toString()
        val id = UUID.randomUUID().toString()

        binding.btnUpload.isEnabled = false
        Toast.makeText(this, "Uploading...", Toast.LENGTH_SHORT).show()

        fun saveRecord(fileUrl: String, fileName: String) {
            val rec = hashMapOf(
                "recordId" to id, "patientId" to uid,
                "title" to title, "recordType" to type,
                "description" to binding.etDescription.text.toString().trim(),
                "fileUrl" to fileUrl, "fileName" to fileName,
                "uploadedAt" to System.currentTimeMillis()
            )
            db.collection("medical_records").document(id).set(rec)
                .addOnSuccessListener {
                    binding.btnUpload.isEnabled = true
                    binding.layoutUpload.visibility = View.GONE
                    selectedUri = null
                    binding.tvSelectedFile.visibility = View.GONE
                    binding.etTitle.text?.clear()
                    binding.etDescription.text?.clear()
                    Toast.makeText(this, "Record uploaded successfully!", Toast.LENGTH_SHORT).show()
                    loadRecords()
                }
                .addOnFailureListener { e ->
                    binding.btnUpload.isEnabled = true
                    Toast.makeText(this, "Upload failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        val uri = selectedUri
        if (uri != null) {
            val ref = FirebaseStorage.getInstance().reference
                .child("medical_records/$uid/$id")
            ref.putFile(uri)
                .continueWithTask { ref.downloadUrl }
                .addOnSuccessListener { url ->
                    saveRecord(url.toString(), title)
                }
                .addOnFailureListener { e ->
                    binding.btnUpload.isEnabled = true
                    Toast.makeText(this, "File upload failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
        } else {
            saveRecord("", title)
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
