package com.monetcarlos.monetsu.manager.dhizuku

import org.junit.Assert.*
import org.junit.Test

class DhizukuGrantPolicyTest {
    private val freezer = DhizukuClient(10_101, "example.freezer", 1_000L, "a".repeat(64))
    private val other = DhizukuClient(10_102, "example.other", 2_000L, "b".repeat(64))
    private val policy = DhizukuGrantPolicy

    @Test fun clientsAreNotAuthorizedByRegistrationAlone() {
        assertFalse(policy.isAuthorized(freezer, freezer, emptySet(), emptySet()))
    }

    @Test fun onceGrantDoesNotSurviveManagerRestart() {
        assertTrue(policy.isAuthorized(freezer, freezer, setOf(freezer), emptySet()))
        assertFalse(policy.isAuthorized(freezer, freezer, emptySet(), emptySet()))
    }

    @Test fun alwaysGrantSurvivesManagerRestartOnlyForRegisteredSameInstall() {
        val saved = policy.remember(emptySet(), freezer)
        assertTrue(policy.isAuthorized(freezer, freezer, emptySet(), saved))
        assertFalse(policy.isAuthorized(null, freezer, emptySet(), saved))
        assertFalse(policy.isAuthorized(other, freezer, emptySet(), saved))
        assertFalse(policy.isAuthorized(other, other, emptySet(), saved))
        assertEquals(freezer, policy.decode(saved.single()))
    }

    @Test fun differentSignerUidOrReinstallationRequiresExplicitNewApproval() {
        val saved = policy.remember(emptySet(), freezer)
        val replacements = listOf(
            freezer.copy(signers = "c".repeat(64)),
            freezer.copy(uid = 10_199),
            freezer.copy(installed = 3_000L),
            freezer.copy(packageName = other.packageName),
        )
        for (replacement in replacements) {
            assertFalse(policy.isAuthorized(replacement, replacement, setOf(freezer), saved))
        }
    }

    @Test fun revokeAndNewConsentNeverGrantAnUnselectedPackage() {
        val saved = policy.remember(policy.remember(emptySet(), freezer), other)
        val revoked = policy.revoke(saved, freezer.packageName)
        assertFalse(policy.isAuthorized(freezer, freezer, emptySet(), revoked))
        assertTrue(policy.isAuthorized(other, other, emptySet(), revoked))
        val newInstall = freezer.copy(installed = 4_000L)
        val changed = policy.remember(saved, newInstall)
        assertFalse(policy.isAuthorized(freezer, freezer, emptySet(), changed))
        assertTrue(policy.isAuthorized(newInstall, newInstall, emptySet(), changed))
        assertTrue(policy.isAuthorized(other, other, emptySet(), changed))
    }

    @Test fun malformedSavedGrantCannotBecomeAuthorized() {
        val malformed = setOf("example.freezer|10101|1000", "example.freezer|10101|1000|x")
        assertTrue(malformed.all { policy.decode(it) == null })
        assertFalse(policy.isAuthorized(freezer, freezer, emptySet(), malformed))
    }
}
