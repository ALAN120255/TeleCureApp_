package com.example.telecure.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.telecure.R
import com.example.telecure.databinding.ItemMedicalRecordBinding
import com.example.telecure.models.MedicalRecord
import java.text.SimpleDateFormat
import java.util.*

class MedicalRecordAdapter(private val onClick: (MedicalRecord) -> Unit) :
    ListAdapter<MedicalRecord, MedicalRecordAdapter.VH>(object : DiffUtil.ItemCallback<MedicalRecord>() {
        override fun areItemsTheSame(a: MedicalRecord, b: MedicalRecord) = a.recordId == b.recordId
        override fun areContentsTheSame(a: MedicalRecord, b: MedicalRecord) = a == b
    }) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemMedicalRecordBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    inner class VH(private val b: ItemMedicalRecordBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(r: MedicalRecord) {
            b.tvTitle.text = r.title
            b.tvType.text = r.recordType
            b.tvDate.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(r.uploadedAt))
            b.tvDescription.text = r.description.ifEmpty { "No description" }
            b.tvFileName.text = r.fileName.ifEmpty { "No file attached" }
            b.ivRecordIcon.setImageResource(R.drawable.ic_medical_record)
            b.btnView.visibility = if (r.fileUrl.isNotEmpty()) View.VISIBLE else View.GONE
            b.btnView.setOnClickListener { onClick(r) }
            b.root.setOnClickListener { onClick(r) }
        }
    }
}
