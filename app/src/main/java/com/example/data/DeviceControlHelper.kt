package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import androidx.core.content.ContextCompat

class DeviceControlHelper(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = runCatching {
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }.getOrNull()

    fun getMediaVolume(): Int = runCatching {
        audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8
    }.getOrDefault(8)

    fun getMaxMediaVolume(): Int = runCatching {
        (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
    }.getOrDefault(15)

    fun setMediaVolume(volume: Int) {
        val manager = audioManager ?: return
        runCatching {
            val max = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val clamped = volume.coerceIn(0, max)
            manager.setStreamVolume(AudioManager.STREAM_MUSIC, clamped, 0)
        }
    }

    fun isMusicActive(): Boolean = runCatching {
        audioManager?.isMusicActive == true
    }.getOrDefault(false)

    fun dispatchMediaKey(keyCode: Int) {
        val manager = audioManager ?: return
        val now = SystemClock.uptimeMillis()
        runCatching {
            val downEvent = KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0)
            val upEvent = KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0)
            manager.dispatchMediaKeyEvent(downEvent)
            manager.dispatchMediaKeyEvent(upEvent)
        }
    }

    fun readBatteryStatus(): Pair<Int, Boolean> {
        val intentFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus = runCatching {
            ContextCompat.registerReceiver(
                appContext,
                null,
                intentFilter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }.getOrNull()
        val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return pct to charging
    }

    /**
     * Android 10–13+ safe Android Auto launcher:
     * 1. Classic Android Auto launcher activity (older versions & some head units)
     * 2. Android 13+ built-in Android Auto settings/projection screen
     * 3. Popular Android 13 aftermarket head-unit Android Auto bridge apps (ZLink, Headunit Reloaded, Carlink, etc.)
     */
    fun openAndroidAuto(): Boolean {
        val pm = appContext.packageManager

        // 1. Standard Android Auto launch intent
        val directLaunch = runCatching { pm.getLaunchIntentForPackage(ANDROID_AUTO_PACKAGE) }.getOrNull()
        if (directLaunch != null) {
            directLaunch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (launchSafe(directLaunch)) return true
        }

        // 2. Android 13+ built-in Android Auto system companion settings activity
        val settingsActivity = Intent().apply {
            component = ComponentName(
                ANDROID_AUTO_PACKAGE,
                "com.google.android.projection.gearhead.companion.settings.DefaultSettingsActivity"
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (launchSafe(settingsActivity)) return true

        // 3. Common Android 13 head-unit projection bridges
        HEAD_UNIT_AUTO_PACKAGES.forEach { pkg ->
            val pkgIntent = runCatching { pm.getLaunchIntentForPackage(pkg) }.getOrNull()
            if (pkgIntent != null) {
                pkgIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (launchSafe(pkgIntent)) return true
            }
        }

        // 4. Fallback: open explicit Android Auto package intent
        val explicitIntent = Intent(Intent.ACTION_MAIN).apply {
            setPackage(ANDROID_AUTO_PACKAGE)
            addCategory(Intent.CATEGORY_LAUNCHER)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (launchSafe(explicitIntent)) return true

        // 5. Fallback: Android 13 Connected Devices / Bluetooth Settings
        val btSettings = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchSafe(btSettings)
    }

    fun openAndroidAutoStorePage(): Boolean {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$ANDROID_AUTO_PACKAGE")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (launchSafe(marketIntent)) return true
        return openWebUrl("https://play.google.com/store/apps/details?id=$ANDROID_AUTO_PACKAGE")
    }

    fun openNavigation(query: String = ""): Boolean {
        val uri = if (query.isBlank()) {
            Uri.parse("geo:0,0?q=")
        } else {
            Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchSafe(intent)
    }

    fun openDialer(): Boolean {
        val intent = Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchSafe(intent)
    }

    fun openMusicApp(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_MUSIC)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (launchSafe(intent)) return true
        val fallback = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchSafe(fallback)
    }

    fun openVoiceCommand(): Boolean {
        val intent = Intent(Intent.ACTION_VOICE_COMMAND).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchSafe(intent)
    }

    fun openWebUrl(url: String): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchSafe(intent)
    }

    private fun launchSafe(intent: Intent): Boolean {
        return runCatching {
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    companion object {
        const val ANDROID_AUTO_PACKAGE = "com.google.android.projection.gearhead"
        private val HEAD_UNIT_AUTO_PACKAGES = listOf(
            "gb.xxy.hr",
            "com.zjinnova.zlink",
            "cn.manstep.phonlink",
            "com.suding.speedplay",
            "com.carlink.app"
        )
    }
}
