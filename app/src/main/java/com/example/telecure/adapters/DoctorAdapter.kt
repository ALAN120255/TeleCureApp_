package com.example.telecure.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.telecure.R
import com.example.telecure.activities.BookAppointmentActivity
import com.example.telecure.databinding.ItemDoctorBinding
import com.example.telecure.models.Doctor
import com.example.telecure.utils.Constants

class DoctorAdapter(private val onBookClick: (Doctor) -> Unit) :
    ListAdapter<Doctor, DoctorAdapter.VH>(object : DiffUtil.ItemCallback<Doctor>() {
        override fun areItemsTheSame(a: Doctor, b: Doctor) = a.uid == b.uid
        override fun areContentsTheSame(a: Doctor, b: Doctor) = a == b
    }) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemDoctorBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    inner class VH(private val b: ItemDoctorBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(d: Doctor) {
            b.tvDoctorName.text = "Dr. ${d.name}"
            b.tvSpecialty.text = d.specialty
            b.tvExperience.text = "${d.experience} yrs exp"
            b.tvRating.text = "${d.rating}"
            b.tvFee.text = "R${d.consultationFee}"
            b.tvHospital.text = d.hospital.ifEmpty { "Hospital not listed" }
            b.tvAvailability.text = if (d.isAvailable) "Available" else "Unavailable"
            b.tvAvailability.setTextColor(
                if (d.isAvailable) 0xFF388E3C.toInt() else 0xFFD32F2F.toInt()
            )
            b.ratingBar.rating = d.rating
            b.tvReviewCount.text = "(${d.reviewCount} reviews)"

            if (d.profileImageUrl.isNotEmpty()) {
                Glide.with(b.root.context)
                    .load(d.profileImageUrl)
                    .placeholder(R.drawable.ic_doctor)
                    .circleCrop()
                    .into(b.ivDoctor)
            } else {
                b.ivDoctor.setImageResource(R.drawable.ic_doctor)
            }

            // BOOK button - directly launches BookAppointmentActivity
            b.btnBook.setOnClickListener {
                val intent = Intent(b.root.context, BookAppointmentActivity::class.java)
                intent.putExtra(Constants.EXTRA_DOCTOR_ID, d.uid)
                b.root.context.startActivity(intent)
            }

            // Card click also books
            b.root.setOnClickListener {
                val intent = Intent(b.root.context, BookAppointmentActivity::class.java)
                intent.putExtra(Constants.EXTRA_DOCTOR_ID, d.uid)
                b.root.context.startActivity(intent)
            }
        }
    }
}
