package com.monetcarlos.monetsu.manager.diagnostics

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Build
import android.view.WindowInsets
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.monetcarlos.monetsu.manager.AppLanguage
import com.monetcarlos.monetsu.manager.BuildConfig
import com.monetcarlos.monetsu.manager.R
import java.time.Instant

/**
 * Minimal, read-only diagnostic screen in a separate process. No privileged
 * service, Compose, glass shaders, native ADB library, or network startup.
 * Reports are shared/exported only by explicit user action.
 */
class StartupDiagnosticsActivity : Activity() {
    private var report = ""
    private lateinit var output: TextView
    private lateinit var share: Button
    private lateinit var export: Button
    private var loadGeneration = 0

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(runCatching { AppLanguage.localizedContext(newBase) }.getOrDefault(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = getString(R.string.ms_crash_log)
        // Android 15+ enforces edge-to-edge at our target SDK. Apply the same
        // explicit inset handling on older supported versions to avoid double padding.
        @Suppress("DEPRECATION")
        window.setDecorFitsSystemWindows(false)
        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            setOnApplyWindowInsetsListener { view, insets ->
                val safe = insets.getInsetsIgnoringVisibility(
                    WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                )
                val padding = StartupDiagnosticsPadding.withInsets(
                    pad, safe.left, safe.top, safe.right, safe.bottom
                )
                // Recompute from the original margin on every dispatch; rotations
                // or repeated insets must never accumulate additional padding.
                view.setPadding(padding.left, padding.top, padding.right, padding.bottom)
                insets
            }
        }
        root.addView(TextView(this).apply {
            text = getString(R.string.ms_crash_log)
            textSize = 23f
        })
        output = TextView(this).apply {
            textSize = 13f
            setTextIsSelectable(true)
            text = getString(R.string.ms_log_loading)
        }
        root.addView(ScrollView(this).apply { addView(output) }, LinearLayout.LayoutParams(-1, 0, 1f))
        fun button(label: Int, action: () -> Unit) = Button(this).apply {
            setText(label)
            setOnClickListener { action() }
            root.addView(this)
        }
        button(R.string.ms_refresh) { refresh() }
        share = button(R.string.ms_log_share) {
            runCatching {
                startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, report)
                }, getString(R.string.ms_log_share)))
            }.onFailure { failure() }
        }
        export = button(R.string.ms_log_export) {
            runCatching {
                startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TITLE, "MonetSU-startup-log.txt")
                }, EXPORT)
            }.onFailure { failure() }
        }
        button(R.string.ms_close) { finish() }
        setContentView(root)
        root.requestApplyInsets()
        refresh()
    }

    private fun refresh() {
        val generation = ++loadGeneration
        share.isEnabled = false
        export.isEnabled = false
        output.setText(R.string.ms_log_loading)
        Thread {
            val text = buildString {
                appendLine("MonetSU ${BuildConfig.VERSION_NAME} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                appendLine("targetSdk: ${applicationInfo.targetSdkVersion}")
                appendLine()
                val crash = runCatching { CrashJournal.latest(this@StartupDiagnosticsActivity) }.getOrNull()
                appendLine(crash ?: getString(R.string.ms_crash_empty))
                // Own-process exit metadata only; omit descriptions and traces which
                // may contain sensitive details. This also captures non-crash exits.
                val exits = runCatching {
                    getSystemService(ActivityManager::class.java)
                        .getHistoricalProcessExitReasons(packageName, 0, 12)
                        .filter { it.processName == packageName }.take(5)
                }.getOrDefault(emptyList())
                for (exit in exits) appendLine(
                    "${Instant.ofEpochMilli(exit.timestamp)} · reason=${exit.reason} · status=${exit.status} · pid=${exit.pid}"
                )
            }
            runOnUiThread {
                if (isFinishing || isDestroyed || generation != loadGeneration) return@runOnUiThread
                report = text
                output.text = report
                share.isEnabled = true
                export.isEnabled = true
            }
        }.start()
    }

    @Deprecated("Framework result API intentionally keeps this screen independent of AndroidX initialization")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != EXPORT || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val snapshot = report
        Thread {
            val success = runCatching {
                requireNotNull(contentResolver.openOutputStream(uri, "wt")).use { it.write(snapshot.toByteArray(Charsets.UTF_8)) }
            }.isSuccess
            runOnUiThread {
                if (!isFinishing && !isDestroyed) Toast.makeText(this,
                    if (success) R.string.ms_log_exported else R.string.ms_log_action_failed, Toast.LENGTH_SHORT).show()
            }
        }.start()
    }

    private fun failure() = Toast.makeText(this, R.string.ms_log_action_failed, Toast.LENGTH_SHORT).show()

    companion object { private const val EXPORT = 91 }
}
