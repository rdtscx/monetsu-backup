package com.monetcarlos.monetsu.manager.adb;

import org.junit.Test;
import static org.junit.Assert.*;

public class PairingAssistGateTest {
    private static final String PKG = PairingAssistGate.SETTINGS_PACKAGE;
    private static final String CODE = PairingAssistGate.CODE_ID;
    private static final String ADDR = PairingAssistGate.ADDRESS_ID;

    private boolean consume(PairingAssistGate gate, long now) {
        return gate.consume(now, true, true, true, true, true, PKG, CODE,
                "012345", ADDR, "192.168.1.2:37057", 37057);
    }

    @Test public void explicitSessionIsOneShot() {
        var gate = new PairingAssistGate();
        assertFalse(consume(gate, 100));
        gate.arm(100);
        assertTrue(consume(gate, 100));
        assertFalse(consume(gate, 101));
    }

    @Test public void cancelsAtExpiryOrExplicitCancel() {
        var gate = new PairingAssistGate();
        gate.arm(100);
        assertFalse(consume(gate, 99));
        assertFalse(consume(gate, 100 + PairingAssistGate.WINDOW_MS));
        gate.arm(100);
        gate.cancel();
        assertFalse(consume(gate, 101));
    }

    @Test public void allPrivacyAndSessionGatesMustHold() {
        var gate = new PairingAssistGate();
        gate.arm(100);
        for (int rejected = 0; rejected < 5; rejected++) {
            assertFalse(gate.consume(101, rejected != 0, rejected != 1, rejected != 2,
                    rejected != 3, rejected != 4, PKG, CODE, "012345", ADDR,
                    "192.168.1.2:37057", 37057));
        }
        assertTrue(consume(gate, 101));
    }

    @Test public void genericCredentialsAndSpoofedNodesNeverMatch() {
        var gate = new PairingAssistGate();
        gate.arm(100);
        assertFalse(gate.consume(101, true, true, true, true, true, "another.app", CODE,
                "012345", ADDR, "192.168.1.2:37057", 37057));
        assertFalse(gate.consume(101, true, true, true, true, true, PKG, "android:id/text1",
                "012345", ADDR, "192.168.1.2:37057", 37057));
        assertFalse(gate.consume(101, true, true, true, true, true, PKG, CODE,
                "012345", "android:id/text2", "192.168.1.2:37057", 37057));
        assertTrue(consume(gate, 101));
    }

    @Test public void requiresExactCodeAndLocalPairingPort() {
        var gate = new PairingAssistGate();
        gate.arm(100);
        for (String invalid : new String[]{"12345", "1234567", "code 123456", "123 456", "１２３４５６", "١٢٣٤٥٦"}) {
            assertFalse(gate.consume(101, true, true, true, true, true, PKG, CODE,
                    invalid, ADDR, "192.168.1.2:37057", 37057));
        }
        for (String invalid : new String[]{"192.168.1.2:37058", "999.168.1.2:37057", "host:37057",
                "192.168.1.2:99999", "192.168.1.2:37057x", "192.168.1.2:0"}) {
            assertFalse(gate.consume(101, true, true, true, true, true, PKG, CODE,
                    "012345", ADDR, invalid, 37057));
        }
        assertTrue(consume(gate, 101));
    }
}
