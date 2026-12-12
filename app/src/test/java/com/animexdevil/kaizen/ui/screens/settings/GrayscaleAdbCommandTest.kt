package com.animexdevil.kaizen.ui.screens.settings

import com.animexdevil.kaizen.NudgeIdentity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Layer L1 (pure JVM). #114: the Grayscale guide printed `com.animexdevil.kaizen` (the class
 * namespace) as the package, so `adb shell pm grant` failed on every device. The expected value is
 * derived from the real applicationId, never typed.
 */
class GrayscaleAdbCommandTest {

    @Test
    fun `command grants to the real applicationId`() {
        assertEquals(
            "adb shell pm grant ${NudgeIdentity.APPLICATION_ID} android.permission.WRITE_SECURE_SETTINGS",
            grayscaleAdbCommand(NudgeIdentity.APPLICATION_ID)
        )
    }

    @Test
    fun `command uses its applicationId argument rather than an embedded class namespace`() {
        // Use intentionally distinct values: the real build currently configures these identities
        // to the same string, which cannot expose a regression if the function substitutes one for
        // the other.
        val applicationId = "com.example.installedapp"
        val classNamespace = "com.example.generatedclasses"
        val words = grayscaleAdbCommand(applicationId).split(' ')
        assertTrue(applicationId in words)
        assertFalse(classNamespace in words)
    }
}
