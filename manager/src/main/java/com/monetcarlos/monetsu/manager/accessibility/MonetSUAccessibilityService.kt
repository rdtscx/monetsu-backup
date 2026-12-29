package com.monetcarlos.monetsu.manager.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.KeyguardManager
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.UserManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.monetcarlos.monetsu.manager.adb.AdbPairingService
import com.monetcarlos.monetsu.manager.adb.PairingAssistGate
import com.monetcarlos.monetsu.manager.adb.PairingAssistSettings
import com.monetcarlos.monetsu.manager.utils.UserHandleCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** User-invoked navigation shortcuts and optional, one-shot local pairing help. */
class MonetSUAccessibilityService : AccessibilityService() {
    private val pairingGate = PairingAssistGate()
    private val handler = Handler(Looper.getMainLooper())
    private val expirePairing = Runnable { cancelPairingAssist() }

    override fun onServiceConnected() {
        super.onServiceConnected()
        connected.value = this
        cancelPairingAssist()
    }

    /** Called only from the explicit assist button in the foreground pairing tutorial. */
    internal fun armPairingAssist(): Boolean {
        if (!PairingAssistSettings.enabled() || !PairingAssistSettings.trustedSettings(this) ||
            !unlocked() || !AdbPairingService.hasLocalPairingSession()) return false
        cancelPairingAssist()
        if (!setPairingEvents(true)) return false
        pairingGate.arm(SystemClock.elapsedRealtime())
        handler.postDelayed(expirePairing, PairingAssistGate.WINDOW_MS)
        return true
    }

    internal fun cancelPairingAssist() {
        pairingGate.cancel()
        handler.removeCallbacks(expirePairing)
        setPairingEvents(false)
    }

    /** No window event subscriptions except while an explicitly armed session is live. */
    private fun setPairingEvents(active: Boolean): Boolean = runCatching {
        val info = serviceInfo
        info.packageNames = arrayOf(PairingAssistGate.SETTINGS_PACKAGE)
        info.eventTypes = if (active) AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED else 0
        info.flags = if (active) info.flags or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            else info.flags and AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS.inv()
        serviceInfo = info
        true
    }.getOrDefault(false)

    private fun unlocked(): Boolean =
        UserHandleCompat.myUserId() == 0 &&
            getSystemService(UserManager::class.java)?.isUserUnlocked == true &&
            getSystemService(KeyguardManager::class.java)?.isKeyguardLocked == false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() != PairingAssistGate.SETTINGS_PACKAGE) return
        inspectPairingWindow(event.windowId)
    }

    /** A local mDNS pairing target may appear after the dialog's content event. */
    @Suppress("DEPRECATION")
    internal fun inspectPairingWindow(eventWindowId: Int? = null) {
        val now = SystemClock.elapsedRealtime()
        if (!pairingGate.isArmed(now) || !PairingAssistSettings.enabled() ||
            !PairingAssistSettings.trustedSettings(this) || !unlocked() ||
            !AdbPairingService.hasLocalPairingSession()) {
            cancelPairingAssist()
            return
        }
        val port = AdbPairingService.localPairingPort() ?: return
        // Read nothing until the active window is trusted and belongs to the
        // recognized Settings window. No generic tree traversal or text search.
        val root = runCatching { rootInActiveWindow }.getOrNull() ?: return
        try {
            if (root.packageName?.toString() != PairingAssistGate.SETTINGS_PACKAGE ||
                !root.isVisibleToUser || (eventWindowId != null && root.windowId != eventWindowId)) return
            val address = uniqueVisibleText(root, PairingAssistGate.ADDRESS_ID) ?: return
            if (!PairingAssistGate.matchesLocalPort(address, port)) return
            val code = uniqueVisibleText(root, PairingAssistGate.CODE_ID) ?: return
            if (pairingGate.consume(now, PairingAssistSettings.enabled(),
                    true, unlocked(), true, AdbPairingService.localPairingPort() == port,
                    PairingAssistGate.SETTINGS_PACKAGE, PairingAssistGate.CODE_ID,
                    code, PairingAssistGate.ADDRESS_ID, address, port)) {
                cancelPairingAssist()
                AdbPairingService.submitAssistedCode(code, port)
            }
        } catch (_: Exception) {
            // OEM restrictions or a closing window: manual input remains available.
        } finally {
            root.recycle()
        }
    }

    @Suppress("DEPRECATION")
    private fun uniqueVisibleText(root: AccessibilityNodeInfo, id: String): String? {
        val nodes = root.findAccessibilityNodeInfosByViewId(id)
        return try {
            nodes.filter { it.isVisibleToUser && !it.isPassword &&
                it.packageName?.toString() == PairingAssistGate.SETTINGS_PACKAGE &&
                it.viewIdResourceName == id && it.windowId == root.windowId
            }.singleOrNull()?.text?.toString()
        } finally {
            nodes.forEach { it.recycle() }
        }
    }

    override fun onInterrupt() = cancelPairingAssist()

    override fun onUnbind(intent: Intent?): Boolean {
        cancelPairingAssist()
        connected.compareAndSet(this, null)
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        cancelPairingAssist()
        connected.compareAndSet(this, null)
        super.onDestroy()
    }

    companion object {
        private val connected = MutableStateFlow<MonetSUAccessibilityService?>(null)
        internal val connection = connected.asStateFlow()
    }
}
