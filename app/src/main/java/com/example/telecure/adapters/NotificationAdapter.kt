package com.example.telecure.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.telecure.R
import com.example.telecure.databinding.ItemNotificationBinding
import com.example.telecure.models.Notification
import java.text.SimpleDateFormat
import java.util.*

class NotificationAdapter(private val onClick: (Notification) -> Unit) :
    ListAdapter<Notification, NotificationAdapter.VH>(object : DiffUtil.ItemCallback<Notification>() {
        override fun areItemsTheSame(a: Notification, b: Notification) = a.notificationId == b.notificationId
        override fun areContentsTheSame(a: Notification, b: Notification) = a == b
    }) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    inner class VH(private val b: ItemNotificationBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(n: Notification) {
            b.tvTitle.text = n.title.ifEmpty { "Notification" }
            b.tvMessage.text = n.message
            val ago = System.currentTimeMillis() - n.createdAt
            b.tvTime.text = when {
                ago < 60_000 -> "Just now"
                ago < 3_600_000 -> "${ago / 60_000}m ago"
                ago < 86_400_000 -> "${ago / 3_600_000}h ago"
                else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(n.createdAt))
            }
            b.root.alpha = if (n.isRead) 0.6f else 1f
            b.ivDot.visibility = if (n.isRead) View.INVISIBLE else View.VISIBLE
            val iconRes = when (n.type) {
                "appointment" -> R.drawable.ic_appointment
                "message" -> R.drawable.ic_chat
                "prescription" -> R.drawable.ic_medical_record
                else -> R.drawable.ic_notification
            }
            b.ivIcon.setImageResource(iconRes)
            b.root.setOnClickListener { onClick(n) }
        }
    }
}
