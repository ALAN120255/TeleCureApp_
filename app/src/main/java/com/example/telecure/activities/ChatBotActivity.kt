package com.example.telecure.activities

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.telecure.R
import com.example.telecure.chatbot.ChatBotManager
import com.example.telecure.databinding.ActivityChatbotBinding
import kotlinx.coroutines.launch

class ChatBotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatbotBinding
    private val botManager = ChatBotManager()
    private val msgs = mutableListOf<ChatBotManager.BotMessage>()
    private lateinit var adapter: BotAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatbotBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "HealthBot AI"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        adapter = BotAdapter()
        binding.rvChatBot.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        binding.rvChatBot.adapter = adapter

        addMsg(botManager.getWelcomeMessage())

        binding.btnSend.setOnClickListener { send() }
        binding.chipSymptoms.setOnClickListener   { binding.etMessage.setText("I have symptoms"); send() }
        binding.chipAdvice.setOnClickListener     { binding.etMessage.setText("Give me health advice"); send() }
        binding.chipAppointment.setOnClickListener{ binding.etMessage.setText("How do I book an appointment?"); send() }
        binding.chipEmergency.setOnClickListener  { binding.etMessage.setText("Emergency help"); send() }
    }

    private fun addMsg(msg: ChatBotManager.BotMessage) {
        msgs.add(msg)
        adapter.submitList(msgs.toList())
        binding.rvChatBot.post { binding.rvChatBot.scrollToPosition(msgs.size - 1) }
    }

    private fun send() {
        val text = binding.etMessage.text.toString().trim()
        if (text.isEmpty()) return
        binding.etMessage.text?.clear()
        addMsg(ChatBotManager.BotMessage(content = text, isBot = false))
        binding.typingIndicator.visibility = View.VISIBLE
        lifecycleScope.launch {
            val reply = botManager.getResponse(text)
            runOnUiThread {
                binding.typingIndicator.visibility = View.GONE
                addMsg(reply)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}

class BotAdapter : ListAdapter<ChatBotManager.BotMessage, RecyclerView.ViewHolder>(
    object : DiffUtil.ItemCallback<ChatBotManager.BotMessage>() {
        override fun areItemsTheSame(a: ChatBotManager.BotMessage, b: ChatBotManager.BotMessage) = a.timestamp == b.timestamp
        override fun areContentsTheSame(a: ChatBotManager.BotMessage, b: ChatBotManager.BotMessage) = a == b
    }
) {
    override fun getItemViewType(pos: Int) = if (getItem(pos).isBot) 0 else 1
    override fun onCreateViewHolder(parent: ViewGroup, type: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return if (type == 0) BotVH(inf.inflate(R.layout.item_bot_message, parent, false))
        else UserVH(inf.inflate(R.layout.item_user_message, parent, false))
    }
    override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) {
        when (h) {
            is BotVH  -> h.tv.text = getItem(pos).content
            is UserVH -> h.tv.text = getItem(pos).content
        }
    }
    class BotVH(v: View)  : RecyclerView.ViewHolder(v) { val tv: TextView = v.findViewById(R.id.tvBotMessage) }
    class UserVH(v: View) : RecyclerView.ViewHolder(v) { val tv: TextView = v.findViewById(R.id.tvUserMessage) }
}
