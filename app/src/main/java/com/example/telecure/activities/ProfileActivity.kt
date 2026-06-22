package com.example.telecure.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.telecure.R
import com.example.telecure.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private var selectedUri: Uri? = null

    private val picker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedUri = result.data?.data
            Glide.with(this).load(selectedUri).circleCrop().into(binding.ivProfile)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "My Profile"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        loadProfile()

        binding.ivProfile.setOnClickListener {
            picker.launch(Intent(Intent.ACTION_PICK).apply { type = "image/*" })
        }

        binding.btnSave.setOnClickListener { saveProfile() }

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
        }
    }

    private fun loadProfile() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                binding.etName.setText(doc.getString("name") ?: "")
                binding.etEmail.setText(doc.getString("email") ?: auth.currentUser?.email ?: "")
                binding.etPhone.setText(doc.getString("phone") ?: "")
                binding.etDob.setText(doc.getString("dateOfBirth") ?: "")
                binding.etAddress.setText(doc.getString("address") ?: "")
                binding.etBloodGroup.setText(doc.getString("bloodGroup") ?: "")
                binding.etAllergies.setText(doc.getString("allergies") ?: "")
                binding.etEmergencyContact.setText(doc.getString("emergencyContact") ?: "")
                binding.tvUserType.text = (doc.getString("userType") ?: "patient").replaceFirstChar { it.uppercase() }
                val img = doc.getString("profileImageUrl") ?: ""
                if (img.isNotEmpty()) Glide.with(this).load(img).placeholder(R.drawable.ic_profile).circleCrop().into(binding.ivProfile)
            }
    }

    private fun saveProfile() {
        val uid = auth.currentUser?.uid ?: return
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSave.isEnabled = false

        val updates = hashMapOf<String, Any>(
            "name" to binding.etName.text.toString().trim(),
            "phone" to binding.etPhone.text.toString().trim(),
            "dateOfBirth" to binding.etDob.text.toString().trim(),
            "address" to binding.etAddress.text.toString().trim(),
            "bloodGroup" to binding.etBloodGroup.text.toString().trim(),
            "allergies" to binding.etAllergies.text.toString().trim(),
            "emergencyContact" to binding.etEmergencyContact.text.toString().trim()
        )

        if (selectedUri != null) {
            val ref = FirebaseStorage.getInstance().reference.child("profile_images/$uid/${UUID.randomUUID()}")
            ref.putFile(selectedUri!!)
                .continueWithTask { ref.downloadUrl }
                .addOnSuccessListener { url ->
                    updates["profileImageUrl"] = url.toString()
                    db.collection("users").document(uid).update(updates)
                        .addOnSuccessListener { done() }
                        .addOnFailureListener { e -> error(e.message) }
                }
                .addOnFailureListener { e -> error(e.message) }
        } else {
            db.collection("users").document(uid).update(updates)
                .addOnSuccessListener { done() }
                .addOnFailureListener { e -> error(e.message) }
        }
    }

    private fun done() {
        binding.progressBar.visibility = View.GONE
        binding.btnSave.isEnabled = true
        Toast.makeText(this, "Profile saved!", Toast.LENGTH_SHORT).show()
    }

    private fun error(msg: String?) {
        binding.progressBar.visibility = View.GONE
        binding.btnSave.isEnabled = true
        Toast.makeText(this, "Error: $msg", Toast.LENGTH_LONG).show()
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
