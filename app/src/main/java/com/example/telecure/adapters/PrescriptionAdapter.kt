package com.example.telecure.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.telecure.databinding.ItemPrescriptionBinding
import com.example.telecure.models.Prescription
import java.text.SimpleDateFormat
import java.util.*

class PrescriptionAdapter : ListAdapter<Prescription, PrescriptionAdapter.VH>(
    object : DiffUtil.ItemCallback<Prescription>() {
        override fun areItemsTheSame(a: Prescription, b: Prescription) = a.prescriptionId == b.prescriptionId
        override fun areContentsTheSame(a: Prescription, b: Prescription) = a == b
    }
) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPrescriptionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    inner class VH(private val b: ItemPrescriptionBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(p: Prescription) {
            b.tvDoctorName.text = "Dr. ${p.doctorName}"
            b.tvDiagnosis.text = p.diagnosis.ifEmpty { "See instructions" }
            b.tvDate.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(p.createdAt))
            b.tvMedCount.text = "${p.medications.size} medication(s)"
            b.tvMedications.text = if (p.medications.isEmpty()) "No medications listed"
            else p.medications.joinToString("\n") { "• ${it.name} - ${it.dosage} (${it.frequency})" }
            b.tvInstructions.text = p.instructions.ifEmpty { "No special instructions" }
            if (p.followUpDate.isNotEmpty()) {
                b.tvFollowUp.text = "Follow-up: ${p.followUpDate}"
                b.tvFollowUp.visibility = View.VISIBLE
            } else {
                b.tvFollowUp.visibility = View.GONE
            }
        }
    }
}
