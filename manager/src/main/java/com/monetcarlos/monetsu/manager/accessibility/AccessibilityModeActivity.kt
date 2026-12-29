package com.monetcarlos.monetsu.manager.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.os.Bundle
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.monetcarlos.monetsu.manager.*
import com.monetcarlos.monetsu.manager.R
import com.monetcarlos.monetsu.manager.adb.PairingAssistSettings

class AccessibilityModeActivity : SubpageActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSubpage {
            val service by MonetSUAccessibilityService.connection.collectAsState()
            var assistedPairing by remember { mutableStateOf(PairingAssistSettings.enabled()) }
            Page(stringResource(R.string.ms_accessibility_mode), ::returnToParent) {
                Label(stringResource(if (service == null) R.string.ms_accessibility_disabled
                    else R.string.ms_running), 19)
                Description(stringResource(R.string.ms_accessibility_mode_description))
                Description(stringResource(R.string.ms_accessibility_mode_scope))
                Block {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Label(stringResource(R.string.ms_pair_assist_title), 15, modifier = Modifier.weight(1f))
                            Switch(assistedPairing, stringResource(R.string.ms_pair_assist_title)) { enabled ->
                                PairingAssistSettings.setEnabled(enabled)
                                assistedPairing = enabled
                                if (!enabled) MonetSUAccessibilityService.connection.value?.cancelPairingAssist()
                            }
                        }
                        Description(stringResource(R.string.ms_pair_assist_description))
                    }
                }
                if (service == null) {
                    Action(stringResource(R.string.ms_accessibility_settings), Modifier.fillMaxWidth(), primary = true) {
                        openAccessibilitySettings(ComponentName(this@AccessibilityModeActivity,
                            MonetSUAccessibilityService::class.java))
                    }
                } else {
                    Block {
                        Line(stringResource(R.string.ms_accessibility_recents)) {
                            runAction(AccessibilityService.GLOBAL_ACTION_RECENTS)
                        }
                        Rule()
                        Line(stringResource(R.string.ms_accessibility_notifications)) {
                            runAction(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS)
                        }
                        Rule()
                        Line(stringResource(R.string.ms_accessibility_quick_settings)) {
                            runAction(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS)
                        }
                    }
                    Action(stringResource(R.string.ms_stop_service), Modifier.fillMaxWidth(), danger = true) {
                        MonetSUAccessibilityService.connection.value?.disableSelf()
                    }
                }
            }
        }
    }

    private fun runAction(action: Int) {
        val handled = MonetSUAccessibilityService.connection.value?.performGlobalAction(action) == true
        if (!handled) Toast.makeText(this, R.string.ms_accessibility_action_unavailable, Toast.LENGTH_SHORT).show()
    }
}
