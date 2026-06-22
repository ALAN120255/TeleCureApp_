package com.example.telecure.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.telecure.R
import com.example.telecure.models.Message
import java.text.SimpleDateFormat
import java.util.*

class ChatAdapter(private val myId: String) :
    ListAdapter<Message, RecyclerView.ViewHolder>(object : DiffUtil.ItemCallback<Message>() {
        override fun areItemsTheSame(a: Message, b: Message) = a.messageId == b.messageId
        override fun areContentsTheSame(a: Message, b: Message) = a == b
    }) {

    override fun getItemViewType(pos: Int) = if (getItem(pos).senderId == myId) 1 else 2

    override fun onCreateViewHolder(parent: ViewGroup, type: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return if (type == 1) SentVH(inf.inflate(R.layout.item_chat_message, parent, false))
        else RecvVH(inf.inflate(R.layout.item_chat_message, parent, false))
    }

    override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) {
        val msg = getItem(pos)
        val fmt = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(msg.timestamp))
        when (h) {
            is SentVH -> {
                h.itemView.findViewById<View>(R.id.layoutSent).visibility = View.VISIBLE
                h.itemView.findViewById<View>(R.id.layoutReceived).visibility = View.GONE
                h.itemView.findViewById<TextView>(R.id.tvMessageSent).text = msg.content
                h.itemView.findViewById<TextView>(R.id.tvTimeSent).text = fmt
            }
            is RecvVH -> {
                h.itemView.findViewById<View>(R.id.layoutSent).visibility = View.GONE
                h.itemView.findViewById<View>(R.id.layoutReceived).visibility = View.VISIBLE
                h.itemView.findViewById<TextView>(R.id.tvMessageReceived).text = msg.content
                h.itemView.findViewById<TextView>(R.id.tvTimeReceived).text = fmt
                h.itemView.findViewById<TextView>(R.id.tvSenderName).text = msg.senderName
            }
        }
    }

    class SentVH(v: View) : RecyclerView.ViewHolder(v)
    class RecvVH(v: View) : RecyclerView.ViewHolder(v)
}
