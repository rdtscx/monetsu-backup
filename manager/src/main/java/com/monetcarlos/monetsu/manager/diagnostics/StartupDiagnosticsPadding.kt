package com.monetcarlos.monetsu.manager.diagnostics

/** Immutable margins for the isolated diagnostic page, independent of UI frameworks. */
internal data class StartupDiagnosticsPadding(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    companion object {
        fun withInsets(base: Int, left: Int, top: Int, right: Int, bottom: Int) =
            StartupDiagnosticsPadding(base + left, base + top, base + right, base + bottom)
    }
}
