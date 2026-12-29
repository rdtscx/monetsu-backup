package com.monetcarlos.monetsu.manager.diagnostics

import org.junit.Assert.assertEquals
import org.junit.Test

class StartupDiagnosticsPaddingTest {
    @Test fun portraitStatusAndNavigationBarsKeepTitleAndButtonsInsideSafeArea() {
        assertEquals(StartupDiagnosticsPadding(16, 48, 16, 40),
            StartupDiagnosticsPadding.withInsets(16, 0, 32, 0, 24))
    }

    @Test fun landscapeCutoutAndSideNavigationInsetsAreHandledIndependently() {
        assertEquals(StartupDiagnosticsPadding(56, 40, 64, 16),
            StartupDiagnosticsPadding.withInsets(16, 40, 24, 48, 0))
    }

    @Test fun repeatedAndChangedInsetsUseOriginalPaddingWithoutAccumulating() {
        val portrait = StartupDiagnosticsPadding.withInsets(16, 0, 32, 0, 24)
        assertEquals(portrait, StartupDiagnosticsPadding.withInsets(16, 0, 32, 0, 24))
        assertEquals(StartupDiagnosticsPadding(16, 16, 16, 16),
            StartupDiagnosticsPadding.withInsets(16, 0, 0, 0, 0))
    }
}
