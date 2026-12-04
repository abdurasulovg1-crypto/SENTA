package uz.voice.control

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast

class CommandExecutor(private val context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun execute(rawCommand: String) {
        val cmd = rawCommand.lowercase().trim()
        val service = VoiceAccessibilityService.instance

        when {
            cmd.contains("chiroqni yoq") || cmd.contains("fonarni yoq") -> toggleFlashlight(true)
            cmd.contains("chiroqni o'chir") || cmd.contains("fonarni o'chir") -> toggleFlashlight(false)

            cmd.contains("orqaga") -> service?.goBack()
            cmd.contains("bosh ekran") || cmd.contains("uyga") -> service?.goHome()
            cmd.contains("oxirgi ilovalar") -> service?.openRecents()
            cmd.contains("bildirishnoma") || cmd.contains("pardani tushir") -> service?.openNotifications()
            cmd.contains("skrinshot") || cmd.contains("ekranni rasmga ol") -> service?.takeScreenshot()

            cmd.contains("pastga") -> service?.scrollDown()
            cmd.contains("tepaga") || cmd.contains("yuqoriga") -> service?.scrollUp()

            cmd.contains("ovozni ko'tar") || cmd.contains("balandroq") -> {
                audioManager.adjustVolume(AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
            }
            cmd.contains("ovozni pasaytir") || cmd.contains("sekinroq") -> {
                audioManager.adjustVolume(AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
            }
            cmd.contains("ovozni o'chir") -> {
                audioManager.adjustVolume(AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI)
            }

            cmd.contains("wifi") || cmd.contains("vayfay") -> {
                context.startActivity(Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            cmd.contains("bluetooth") || cmd.contains("blyutuz") -> {
                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }

            cmd.startsWith("och ") -> {
                val appName = cmd.removePrefix("och ").trim()
                openAppByName(appName)
            }

            cmd.startsWith("bos ") -> {
                val buttonText = cmd.removePrefix("bos ").trim()
                service?.clickByText(buttonText)
            }

            cmd.contains("qo'ng'iroq qil") || cmd.contains("telefon qil") -> {
                val number = cmd.filter { it.isDigit() || it == '+' }
                if (number.isNotEmpty()) {
                    val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                }
            }
        }
    }

    private fun toggleFlashlight(state: Boolean) {
        try {
            val cameraId = cameraManager.cameraIdList[0]
            cameraManager.setTorchMode(cameraId, state)
        } catch (e: Exception) {
            Toast.makeText(context, "Chiroqni boshqarishda xatolik", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openAppByName(appName: String) {
        val pm = context.packageManager
        val packages = pm.getInstalledApplications(0)
        for (appInfo in packages) {
            val label = pm.getApplicationLabel(appInfo).toString().lowercase()
            if (label.contains(appName)) {
                val launchIntent = pm.getLaunchIntentForPackage(appInfo.packageName)
                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launchIntent)
                    return
                }
            }
        }
    }
}
