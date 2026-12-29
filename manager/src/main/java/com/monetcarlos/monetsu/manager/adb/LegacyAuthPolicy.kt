package com.monetcarlos.monetsu.manager.adb

/** No-auth and malformed handshakes never become authorized legacy sessions. */
internal object LegacyAuthPolicy {
    enum class Decision { CONNECTED, REQUEST_CONSENT, REJECT }

    fun isChallenge(message: AdbMessage): Boolean =
        message.command == AdbProtocol.A_AUTH &&
            message.arg0 == AdbProtocol.ADB_AUTH_TOKEN && message.arg1 == 0 &&
            message.data_length == 20 && message.data?.size == 20

    fun afterSignature(message: AdbMessage, allowEnrollment: Boolean): Decision = when {
        message.command == AdbProtocol.A_CNXN -> Decision.CONNECTED
        allowEnrollment && isChallenge(message) -> Decision.REQUEST_CONSENT
        else -> Decision.REJECT
    }
}
