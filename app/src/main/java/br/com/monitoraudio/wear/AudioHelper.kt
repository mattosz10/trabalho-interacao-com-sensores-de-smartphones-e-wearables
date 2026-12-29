package br.com.monitoraudio.wear

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings

/** Representa as saídas de áudio atualmente disponibilizadas pelo sistema. */
data class AudioOutputStatus(
    val audioOutputFeatureAvailable: Boolean,
    val devices: List<AudioDeviceInfo>
) {
    val speakerAvailable: Boolean
        get() = devices.any {
            it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER ||
                it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE
        }

    val bluetoothA2dpAvailable: Boolean
        get() = devices.any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP }

    val bluetoothScoAvailable: Boolean
        get() = devices.any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO }

    val bluetoothLeHeadsetAvailable: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            devices.any { it.type == AudioDeviceInfo.TYPE_BLE_HEADSET }

    val bluetoothLeSpeakerAvailable: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            devices.any { it.type == AudioDeviceInfo.TYPE_BLE_SPEAKER }

    val bluetoothLeBroadcastAvailable: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            devices.any { it.type == AudioDeviceInfo.TYPE_BLE_BROADCAST }

    val bluetoothAvailable: Boolean
        get() = bluetoothA2dpAvailable ||
            bluetoothScoAvailable ||
            bluetoothLeHeadsetAvailable ||
            bluetoothLeSpeakerAvailable ||
            bluetoothLeBroadcastAvailable

    val anyOutputAvailable: Boolean
        get() = devices.isNotEmpty()
}

class AudioHelper(context: Context) {

    private val appContext = context.applicationContext
    private val packageManager = appContext.packageManager
    private val audioManager =
        appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    /** Verifica se o dispositivo declara suporte a alguma saída de áudio. */
    fun hasAudioOutputFeature(): Boolean {
        return packageManager.hasSystemFeature(PackageManager.FEATURE_AUDIO_OUTPUT)
    }

    /** Retorna as saídas conectadas que o Android disponibiliza no momento. */
    fun getOutputDevices(): List<AudioDeviceInfo> {
        if (!hasAudioOutputFeature()) return emptyList()

        return audioManager
            .getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .toList()
    }

    /** Verifica se uma saída específica está disponível. */
    fun audioOutputAvailable(type: Int): Boolean {
        return getOutputDevices().any { it.type == type }
    }

    /** Reúne o estado atual das saídas relevantes para o aplicativo. */
    fun getOutputStatus(): AudioOutputStatus {
        return AudioOutputStatus(
            audioOutputFeatureAvailable = hasAudioOutputFeature(),
            devices = getOutputDevices()
        )
    }

    /** Observa alterações na lista de saídas de áudio conectadas. */
    fun registerAudioDeviceCallback(
        onStatusChanged: (AudioOutputStatus) -> Unit
    ): AudioDeviceCallback {
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
                super.onAudioDevicesAdded(addedDevices)
                onStatusChanged(getOutputStatus())
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
                super.onAudioDevicesRemoved(removedDevices)
                onStatusChanged(getOutputStatus())
            }
        }

        audioManager.registerAudioDeviceCallback(
            callback,
            Handler(Looper.getMainLooper())
        )

        onStatusChanged(getOutputStatus())
        return callback
    }

    /** Cancela o monitoramento iniciado por registerAudioDeviceCallback. */
    fun unregisterAudioDeviceCallback(callback: AudioDeviceCallback) {
        audioManager.unregisterAudioDeviceCallback(callback)
    }

    /** Abre a tela de configurações Bluetooth do sistema. */
    fun openBluetoothSettings(context: Context): Boolean {
        return try {
            context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    /** Converte o tipo de saída em um nome legível. */
    fun getDeviceDescription(device: AudioDeviceInfo): String {
        val typeName = when (device.type) {
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE -> "Alto-falante integrado"

            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Bluetooth A2DP"
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth SCO"
            AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Fone com fio e microfone"
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Fone com fio"
            AudioDeviceInfo.TYPE_USB_HEADSET -> "Headset USB"
            AudioDeviceInfo.TYPE_USB_DEVICE -> "Áudio USB"
            else -> describeBluetoothLeDevice(device.type) ?: "Saída de áudio"
        }

        val productName = device.productName?.toString()?.trim().orEmpty()
        return if (productName.isEmpty()) typeName else "$typeName — $productName"
    }

    private fun describeBluetoothLeDevice(type: Int): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            when (type) {
                AudioDeviceInfo.TYPE_BLE_HEADSET -> return "Fone Bluetooth LE"
                AudioDeviceInfo.TYPE_BLE_SPEAKER -> return "Alto-falante Bluetooth LE"
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            type == AudioDeviceInfo.TYPE_BLE_BROADCAST
        ) {
            return "Bluetooth LE Broadcast"
        }

        return null
    }
}
