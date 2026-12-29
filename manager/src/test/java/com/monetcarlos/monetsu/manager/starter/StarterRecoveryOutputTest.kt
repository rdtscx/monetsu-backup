package com.monetcarlos.monetsu.manager.starter

import org.junit.Assert.*
import org.junit.Test

class StarterRecoveryOutputTest {
    @Test fun splitMarkerWaitsForCompleteLine() {
        val output = StarterRecoveryOutput()
        output.append("info: starter begin\ninfo: MonetSU recovery candidate 123:")
        assertNull(output.candidate())
        output.append("456")
        assertNull(output.candidate())
        output.append("789\n")
        assertEquals("123:456789", output.candidate())
    }

    @Test fun ambiguousOrMalformedMarkerDoesNotRestart() {
        val output = StarterRecoveryOutput()
        output.append("info: MonetSU recovery candidate 1:2;bad\n")
        assertNull(output.candidate())
        output.append("info: MonetSU recovery candidate 1:2\ninfo: MonetSU recovery candidate 3:4\n")
        assertNull(output.candidate())
    }

    @Test fun onlyManualMissingBinderWithProofCanRetry() {
        assertTrue(StarterRecoveryOutput.canRetry(true, false, false, false, false, true))
        assertFalse(StarterRecoveryOutput.canRetry(false, false, false, false, false, true))
        assertFalse(StarterRecoveryOutput.canRetry(true, true, false, false, false, true))
        assertFalse(StarterRecoveryOutput.canRetry(true, false, true, false, false, true))
        assertFalse(StarterRecoveryOutput.canRetry(true, false, false, true, false, true))
        assertFalse(StarterRecoveryOutput.canRetry(true, false, false, false, true, true))
        assertFalse(StarterRecoveryOutput.canRetry(true, false, false, false, false, false))
    }
}
