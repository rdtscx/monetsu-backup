package com.monetcarlos.monetsu.manager.adb;

import org.junit.Test;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AdbIdentityPolicyTest {
    @Test
    public void authorizedIdentityReusedInBothModes() throws Exception {
        Object saved = new Object();
        for (boolean manual : new boolean[]{false, true}) {
            assertSame(saved, AdbIdentityPolicy.loadOrCreate(manual, () -> saved, () -> {
                fail("Existing identity must never be replaced");
                return null;
            }));
        }
    }

    @Test
    public void missingIdentityRequiresExplicitPairing() throws Exception {
        AtomicInteger creates = new AtomicInteger();
        try {
            AdbIdentityPolicy.loadOrCreate(false, () -> null, () -> creates.incrementAndGet());
            fail("Automatic reconnect may not enroll a new key");
        } catch (AdbIdentityPolicy.UnusableIdentityException expected) {
            assertEquals(0, creates.get());
        }
        assertEquals(Integer.valueOf(1), AdbIdentityPolicy.loadOrCreate(true, () -> null, () -> creates.incrementAndGet()));
    }

    @Test
    public void transientReadErrorsNeverRotateIdentityEvenWhenManuallyPairing() throws Exception {
        IOException unavailable = new IOException("temporary unavailable");
        for (boolean manual : new boolean[]{false, true}) {
            try {
                AdbIdentityPolicy.loadOrCreate(manual, () -> { throw unavailable; }, () -> {
                    fail("Unknown failure must not replace persisted key");
                    return null;
                });
                fail("Expected read error");
            } catch (IOException actual) {
                assertSame(unavailable, actual);
            }
        }
    }

    @Test
    public void confirmedUnusableKeyRotatesOnlyAfterExplicitPairing() throws Exception {
        AtomicInteger writes = new AtomicInteger();
        AdbIdentityPolicy.UnusableIdentityException error =
                new AdbIdentityPolicy.UnusableIdentityException("permanent");
        try {
            AdbIdentityPolicy.loadOrCreate(false, () -> { throw error; }, () -> writes.incrementAndGet());
            fail("Automatic reconnect may not replace a corrupt identity");
        } catch (AdbIdentityPolicy.UnusableIdentityException actual) {
            assertSame(error, actual);
            assertEquals(0, writes.get());
        }
        assertEquals(Integer.valueOf(1), AdbIdentityPolicy.loadOrCreate(true,
                () -> { throw error; }, () -> writes.incrementAndGet()));
    }

    @Test
    public void unpersistedIdentityIsNeverReturned() {
        IOException writeFailed = new IOException("could not persist");
        try {
            AdbIdentityPolicy.loadOrCreate(true, () -> null, () -> { throw writeFailed; });
            fail("Expected write error");
        } catch (IOException actual) {
            assertSame(writeFailed, actual);
        } catch (Exception unexpected) {
            fail(unexpected.toString());
        }
    }
}
