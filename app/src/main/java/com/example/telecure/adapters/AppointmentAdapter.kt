package com.example.telecure.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.telecure.R
import com.example.telecure.databinding.ItemAppointmentBinding
import com.example.telecure.models.Appointment
import com.example.telecure.utils.Constants

/**
 * Single adapter used by both patients and doctors viewing "My Appointments".
 *
 * currentUserType controls what's shown:
 *   - "doctor"  → card shows the PATIENT's name, Accept/Reject buttons appear
 *                  on pending appointments, Join Call appears once confirmed.
 *   - "patient" → card shows the DOCTOR's name/specialty/photo, Accept/Reject
 *                  buttons never appear (only the doctor can decide), Join
 *                  Call appears once confirmed.
 *
 * Chat is always available to both sides regardless of status.
 */
class AppointmentAdapter(
    private val currentUserType: String = Constants.USER_TYPE_PATIENT,
    private val onClick:  (Appointment) -> Unit,
    private val onJoin:   ((Appointment) -> Unit)? = null,
    private val onChat:   ((Appointment) -> Unit)? = null,
    private val onAccept: ((Appointment) -> Unit)? = null,
    private val onReject: ((Appointment) -> Unit)? = null
) : ListAdapter<Appointment, AppointmentAdapter.VH>(object : DiffUtil.ItemCallback<Appointment>() {
    override fun areItemsTheSame(a: Appointment, b: Appointment) = a.appointmentId == b.appointmentId
    override fun areContentsTheSame(a: Appointment, b: Appointment) = a == b
}) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemAppointmentBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    inner class VH(private val b: ItemAppointmentBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(a: Appointment) {

            val isDoctorView = currentUserType == Constants.USER_TYPE_DOCTOR

            if (isDoctorView) {
                b.tvDoctorName.text = a.patientName.ifEmpty { "Patient" }
                b.tvSpecialty.text  = a.symptoms.ifEmpty { "No symptoms noted" }
                b.ivDoctor.setImageResource(R.drawable.ic_profile)
            } else {
                b.tvDoctorName.text = "Dr. ${a.doctorName}"
                b.tvSpecialty.text  = a.doctorSpecialty
                if (a.doctorImageUrl.isNotEmpty()) {
                    Glide.with(b.root.context).load(a.doctorImageUrl)
                        .placeholder(R.drawable.ic_doctor).circleCrop().into(b.ivDoctor)
                } else {
                    b.ivDoctor.setImageResource(R.drawable.ic_doctor)
                }
            }

            b.tvDate.text   = a.date
            b.tvTime.text   = a.timeSlot
            b.tvType.text   = a.consultationType.replaceFirstChar { it.uppercase() }
            b.tvStatus.text = a.status.replaceFirstChar { it.uppercase() }

            val statusColor = when (a.status) {
                Constants.STATUS_CONFIRMED -> 0xFF4CAF50.toInt() // green
                Constants.STATUS_PENDING   -> 0xFFFF9800.toInt() // orange
                Constants.STATUS_COMPLETED -> 0xFF2196F3.toInt() // blue
                else                       -> 0xFFF44336.toInt() // red (cancelled)
            }
            b.tvStatus.setTextColor(statusColor)

            // Join Call: only once confirmed AND it's a video consultation
            val showJoin = a.status == Constants.STATUS_CONFIRMED && a.consultationType == "video"
            b.btnJoinCall.visibility = if (showJoin) View.VISIBLE else View.GONE
            b.btnJoinCall.setOnClickListener { onJoin?.invoke(a) }

            // Accept / Reject: doctor-only, pending-only
            val showAcceptReject = isDoctorView && a.status == Constants.STATUS_PENDING
            b.layoutDoctorActions.visibility = if (showAcceptReject) View.VISIBLE else View.GONE
            b.btnAccept.setOnClickListener { onAccept?.invoke(a) }
            b.btnReject.setOnClickListener { onReject?.invoke(a) }

            // Chat is always available
            b.btnChat.setOnClickListener { onChat?.invoke(a) }
            b.root.setOnClickListener { onClick(a) }
        }
    }
}
