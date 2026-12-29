package com.monetcarlos.monetsu.manager.adb

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.monetcarlos.monetsu.manager.MonetSUSettings

internal object PairingAssistSettings {
    private const val KEY = "assist_wireless_pairing"

    fun enabled(): Boolean = MonetSUSettings.getPreferences().getBoolean(KEY, false)

    fun setEnabled(enabled: Boolean) {
        MonetSUSettings.getPreferences().edit().putBoolean(KEY, enabled).apply()
    }

    @Suppress("DEPRECATION")
    fun trustedSettings(context: Context): Boolean = runCatching {
        val pm = context.packageManager
        val app = pm.getApplicationInfo(PairingAssistGate.SETTINGS_PACKAGE, 0)
        app.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0 &&
                pm.checkSignatures("android", PairingAssistGate.SETTINGS_PACKAGE) == PackageManager.SIGNATURE_MATCH
    }.getOrDefault(false)
}
