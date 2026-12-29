package com.monetcarlos.monetsu.manager.starter

/** Accept only an exact bounded marker from the native starter's output. */
internal class StarterRecoveryOutput {
    private val marker = Regex("(?:^|[\\r\\n])info: MonetSU recovery candidate ([0-9]{1,10}:[0-9]{1,20})(?=[\\r\\n])")
    private val tail = StringBuilder()
    private var token: String? = null
    private var ambiguous = false

    fun append(output: String) {
        tail.append(output)
        marker.findAll(tail).forEach {
            val current = it.groupValues[1]
            if (token != null && token != current) ambiguous = true
            token = current
        }
        if (tail.length > 512) tail.delete(0, tail.length - 512)
    }

    fun candidate(): String? = token?.takeUnless { ambiguous }

    companion object {
        fun canRetry(manual: Boolean, hadBinder: Boolean, offline: Boolean, replace: Boolean,
                     hasBinder: Boolean, hasCandidate: Boolean) =
            manual && !hadBinder && !offline && !replace && !hasBinder && hasCandidate
    }
}
