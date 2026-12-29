package com.monetcarlos.monetsu.manager.adb

import org.junit.Assert.*
import org.junit.Test

class LegacyAuthPolicyTest {
    private val challenge = AdbMessage(AdbProtocol.A_AUTH, AdbProtocol.ADB_AUTH_TOKEN, 0, ByteArray(20))
    private val connection = AdbMessage(AdbProtocol.A_CNXN, 0, 0, "device::")
    @Test fun initialNoAuthConnectionRejected() {
        assertFalse(LegacyAuthPolicy.isChallenge(connection))
        assertTrue(LegacyAuthPolicy.isChallenge(challenge))
        assertFalse(LegacyAuthPolicy.isChallenge(AdbMessage(AdbProtocol.A_AUTH, AdbProtocol.ADB_AUTH_TOKEN, 0, ByteArray(19))))
    }
    @Test fun explicitEnrollmentOnlyAfterValidChallenge() {
        assertEquals(LegacyAuthPolicy.Decision.REJECT, LegacyAuthPolicy.afterSignature(challenge, false))
        assertEquals(LegacyAuthPolicy.Decision.REQUEST_CONSENT, LegacyAuthPolicy.afterSignature(challenge, true))
        assertEquals(LegacyAuthPolicy.Decision.CONNECTED, LegacyAuthPolicy.afterSignature(connection, false))
        assertEquals(LegacyAuthPolicy.Decision.REJECT, LegacyAuthPolicy.afterSignature(AdbMessage(AdbProtocol.A_STLS,0,0,""),true))
    }
}
