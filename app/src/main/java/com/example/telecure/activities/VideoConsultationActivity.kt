package com.example.telecure.activities

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.telecure.databinding.ActivityVideoConsultationBinding
import com.example.telecure.utils.Constants
import org.jitsi.meet.sdk.JitsiMeet
import org.jitsi.meet.sdk.JitsiMeetActivity
import org.jitsi.meet.sdk.JitsiMeetConferenceOptions
import java.net.URL

class VideoConsultationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVideoConsultationBinding
    private var channelName = ""
    private val PERMS = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
    private val REQ = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoConsultationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "Video Consultation"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        channelName = intent.getStringExtra(Constants.EXTRA_CHANNEL_NAME)
            ?: "telecure${System.currentTimeMillis()}"

        binding.tvChannelName.text = "Room: $channelName"
        binding.tvStatus.text = "Ready"
        binding.tvWaiting.text = "Tap 'Start Video Consultation' to join.\n\nShare the room name with your doctor:\n$channelName"

        binding.btnStartCall.setOnClickListener { checkAndStart() }
        binding.btnEndCall.setOnClickListener { finish() }
        binding.btnMute.setOnClickListener {
            Toast.makeText(this, "Mute controls available inside the video call", Toast.LENGTH_SHORT).show()
        }
        binding.btnCamera.setOnClickListener { checkAndStart() }
        binding.btnSwitchCamera.setOnClickListener { checkAndStart() }
        binding.btnSpeaker.setOnClickListener {
            Toast.makeText(this, "Speaker controls available inside the video call", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkAndStart() {
        if (PERMS.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
            startVideoCall()
        } else {
            ActivityCompat.requestPermissions(this, PERMS, REQ)
        }
    }

    override fun onRequestPermissionsResult(req: Int, perms: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(req, perms, results)
        if (req == REQ && results.all { it == PackageManager.PERMISSION_GRANTED }) {
            startVideoCall()
        } else {
            Toast.makeText(this, "Camera & microphone permissions are required for video calls", Toast.LENGTH_LONG).show()
        }
    }

    private fun startVideoCall() {
        try {
            val serverURL = URL("https://meet.jit.si")
            val defaultOptions = JitsiMeetConferenceOptions.Builder()
                .setServerURL(serverURL)
                .setFeatureFlag("welcomepage.enabled", false)
                .build()
            JitsiMeet.setDefaultConferenceOptions(defaultOptions)

            val options = JitsiMeetConferenceOptions.Builder()
                .setServerURL(serverURL)
                .setRoom(channelName)
                .setAudioMuted(false)
                .setVideoMuted(false)
                .setFeatureFlag("welcomepage.enabled", false)
                .setFeatureFlag("chat.enabled", true)
                .setFeatureFlag("invite.enabled", false)
                .setFeatureFlag("raise-hand.enabled", false)
                .build()

            binding.tvStatus.text = "Connecting..."
            JitsiMeetActivity.launch(this, options)

        } catch (e: Exception) {
            Toast.makeText(this, "Could not start video call: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
