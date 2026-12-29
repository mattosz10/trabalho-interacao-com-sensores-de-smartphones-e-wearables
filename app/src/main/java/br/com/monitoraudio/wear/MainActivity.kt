package br.com.monitoraudio.wear

import android.app.Activity
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var audioHelper: AudioHelper
    private lateinit var featureStatusText: TextView
    private lateinit var speakerStatusText: TextView
    private lateinit var a2dpStatusText: TextView
    private lateinit var bluetoothStatusText: TextView
    private lateinit var bluetoothLeStatusText: TextView
    private lateinit var outputsText: TextView
    private lateinit var playbackStatusText: TextView

    private var audioDeviceCallback: AudioDeviceCallback? = null
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        audioHelper = AudioHelper(this)
        bindViews()
        bindActions()
    }

    override fun onStart() {
        super.onStart()
        audioDeviceCallback = audioHelper.registerAudioDeviceCallback(::renderStatus)
    }

    override fun onStop() {
        audioDeviceCallback?.let(audioHelper::unregisterAudioDeviceCallback)
        audioDeviceCallback = null
        stopPlayback()
        super.onStop()
    }

    private fun bindViews() {
        featureStatusText = findViewById(R.id.featureStatusText)
        speakerStatusText = findViewById(R.id.speakerStatusText)
        a2dpStatusText = findViewById(R.id.a2dpStatusText)
        bluetoothStatusText = findViewById(R.id.bluetoothStatusText)
        bluetoothLeStatusText = findViewById(R.id.bluetoothLeStatusText)
        outputsText = findViewById(R.id.outputsText)
        playbackStatusText = findViewById(R.id.playbackStatusText)
    }

    private fun bindActions() {
        findViewById<Button>(R.id.refreshButton).setOnClickListener {
            renderStatus(audioHelper.getOutputStatus())
        }

        findViewById<Button>(R.id.bluetoothButton).setOnClickListener {
            val opened = audioHelper.openBluetoothSettings(this)
            if (!opened) {
                showMessage(getString(R.string.bluetooth_settings_unavailable))
            }
        }

        findViewById<Button>(R.id.playButton).setOnClickListener {
            playTestAudio()
        }

        findViewById<Button>(R.id.stopButton).setOnClickListener {
            stopPlayback()
        }
    }

    private fun renderStatus(status: AudioOutputStatus) {
        featureStatusText.text = getString(
            if (status.audioOutputFeatureAvailable) {
                R.string.audio_feature_available
            } else {
                R.string.audio_feature_unavailable
            }
        )

        speakerStatusText.text = getString(
            R.string.speaker_status,
            availabilityText(status.speakerAvailable)
        )

        a2dpStatusText.text = getString(
            R.string.a2dp_status,
            availabilityText(status.bluetoothA2dpAvailable)
        )

        bluetoothStatusText.text = getString(
            R.string.bluetooth_status,
            availabilityText(status.bluetoothAvailable)
        )

        val bluetoothLeAvailable = status.bluetoothLeHeadsetAvailable ||
            status.bluetoothLeSpeakerAvailable ||
            status.bluetoothLeBroadcastAvailable
        bluetoothLeStatusText.text = getString(
            R.string.bluetooth_le_status,
            availabilityText(bluetoothLeAvailable)
        )

        outputsText.text = if (status.devices.isEmpty()) {
            getString(R.string.no_outputs_found)
        } else {
            status.devices.joinToString(separator = "\n") { device ->
                "• ${audioHelper.getDeviceDescription(device)}"
            }
        }
    }

    private fun playTestAudio() {
        val status = audioHelper.getOutputStatus()
        if (!status.audioOutputFeatureAvailable || !status.anyOutputAvailable) {
            playbackStatusText.setText(R.string.no_audio_output_for_playback)
            showMessage(getString(R.string.no_audio_output_for_playback))
            return
        }

        stopPlayback(updateStatus = false)

        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val player = MediaPlayer.create(
            this,
            R.raw.audio_test,
            attributes,
            0
        )

        if (player == null) {
            playbackStatusText.setText(R.string.audio_load_failed)
            showMessage(getString(R.string.audio_load_failed))
            return
        }

        mediaPlayer = player

        player.setOnCompletionListener { completedPlayer ->
            releasePlayer(completedPlayer)
            playbackStatusText.setText(R.string.playback_finished)
        }

        player.setOnErrorListener { failedPlayer, _, _ ->
            releasePlayer(failedPlayer)
            playbackStatusText.setText(R.string.playback_error)
            true
        }

        try {
            player.start()
            playbackStatusText.setText(R.string.playback_running)
        } catch (_: IllegalStateException) {
            releasePlayer(player)
            playbackStatusText.setText(R.string.playback_error)
        }
    }

    private fun stopPlayback(updateStatus: Boolean = true) {
        val player = mediaPlayer ?: return
        mediaPlayer = null

        try {
            if (player.isPlaying) player.stop()
        } catch (_: IllegalStateException) {
            // O player pode ter encerrado a reprodução antes da chamada.
        } finally {
            player.release()
        }

        if (updateStatus) {
            playbackStatusText.setText(R.string.playback_stopped)
        }
    }

    private fun releasePlayer(player: MediaPlayer) {
        if (mediaPlayer === player) {
            mediaPlayer = null
        }
        player.release()
    }

    private fun availabilityText(available: Boolean): String {
        return getString(
            if (available) R.string.available else R.string.not_detected
        )
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
