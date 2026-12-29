package com.monetcarlos.monetsu.manager.adb

import com.monetcarlos.monetsu.manager.MonetSUSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal object PairingStatus {
    enum class Phase { READY, SEARCHING, CODE_FOUND, CONNECTING, PAIRED, FAILED }

    const val START_AFTER_PAIR = "start_after_wireless_pair"
    internal const val PAIRED_KEY = "wireless_pairing_confirmed"
    internal const val LEGACY_AUTHORIZED_KEY = "legacy_tcp_authorized"
    private val current = MutableStateFlow(
        if (isPaired()) Phase.PAIRED
        else Phase.READY
    )
    val phase = current.asStateFlow()
    private val successfulPairs = MutableStateFlow(0L)
    val generation = successfulPairs.asStateFlow()

    fun isPaired(): Boolean = MonetSUSettings.getPreferences().getBoolean(PAIRED_KEY, false)

    fun update(next: Phase) {
        current.value = next
    }

    // Do not claim a new authorization until the marker is durably written.
    private fun persist(key: String): Boolean {
        val prefs = MonetSUSettings.getPreferences()
        if (prefs.getBoolean(key, false)) return true
        val saved = prefs.edit().putBoolean(key, true).commit() && prefs.getBoolean(key, false)
        if (!saved) prefs.edit().remove(key).commit()
        return saved
    }

    fun confirm(): Boolean {
        if (!persist(PAIRED_KEY)) return false
        successfulPairs.value += 1L
        update(Phase.PAIRED)
        return true
    }

    fun isLegacyAuthorized(): Boolean = MonetSUSettings.getPreferences().getBoolean(LEGACY_AUTHORIZED_KEY, false)

    fun confirmLegacy(): Boolean = persist(LEGACY_AUTHORIZED_KEY)

    /** For explicit revocation only, never for a connection/port/Keystore error. */
    fun requirePairing() {
        MonetSUSettings.getPreferences().edit().remove(PAIRED_KEY).commit()
        if (current.value == Phase.PAIRED) update(Phase.READY)
    }

    fun requireLegacyAuthorization() {
        MonetSUSettings.getPreferences().edit().remove(LEGACY_AUTHORIZED_KEY).commit()
    }

    /** The key store transaction removes both old-identity markers. */
    internal fun onIdentityReplaced() {
        if (current.value == Phase.PAIRED) update(Phase.READY)
    }

    fun finishSearch() {
        if (current.value in setOf(Phase.SEARCHING, Phase.CODE_FOUND, Phase.CONNECTING)) {
            update(
                if (isPaired()) Phase.PAIRED
                else Phase.READY
            )
        }
    }
}
