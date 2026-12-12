package com.animexdevil.kaizen.service

import android.view.accessibility.AccessibilityEvent
import com.animexdevil.kaizen.BuildConfig
import com.animexdevil.kaizen.NudgeIdentity
import com.animexdevil.kaizen.domain.block.BlockLaunchGate
import com.animexdevil.kaizen.testing.SourceScan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The application ID and class namespace are separate Android concepts even when this app currently
 * declares the same string for both. This contract keeps each value tied to its own source rather than
 * assuming their text must differ ([#33](https://github.com/astraedus/nudge/issues/33)).
 *
 * `applicationId` is what an accessibility event carries as its package. `namespace` is the package
 * prefix generated for app classes and `BuildConfig`. `NudgeAccessibilityService` derives its class
 * namespace from `BuildConfig::class.java`, while `NudgeIdentity` reads the application ID from
 * `BuildConfig.APPLICATION_ID`; neither value is hard-coded in the test.
 *
 * The assertions below pin each identity to the actual build declarations and ensure the service and
 * pure gate recognize real Kaizen class names. They do not require the two strings to differ: that is
 * not an Android requirement and the app's configured `applicationId` and `namespace` currently match.
 */
class OwnClassNamespaceContractTest {

    /** Real class names this app really does emit in `AccessibilityEvent.getClassName()`. */
    private val realOwnClassNames = listOf(
        BlockLaunchGate.MAIN_APP_ACTIVITY_CLASS,
        "com.animexdevil.kaizen.ui.overlay.BlockOverlayActivity",
        AwarenessOverlayWindow.CLASS_NAME
    )

    private val appBuildGradle: String by lazy {
        SourceScan.appFile("build.gradle.kts").readText()
    }

    private fun buildValue(key: String): String =
        Regex("""$key\s*=\s*"([^"]+)"""").find(appBuildGradle)?.groupValues?.get(1)
            ?: error("$key not found in app/build.gradle.kts")

    @Test
    fun `application id and class namespace are derived from their own build sources`() {
        assertEquals(BuildConfig.APPLICATION_ID, NudgeIdentity.APPLICATION_ID)
        assertEquals(
            BuildConfig::class.java.name.substringBeforeLast('.'),
            NudgeIdentity.CLASS_NAMESPACE
        )
    }

    @Test
    fun `the test identities are the ones the build file declares`() {
        assertEquals(
            "NudgeIdentity.APPLICATION_ID must be the applicationId the app actually ships with",
            buildValue("applicationId"),
            NudgeIdentity.APPLICATION_ID
        )
        assertEquals(
            "NudgeIdentity.CLASS_NAMESPACE must be the namespace the app's classes actually live in",
            buildValue("namespace"),
            NudgeIdentity.CLASS_NAMESPACE
        )
    }

    @Test
    fun `production derives the class namespace, and the pure gate's literal agrees with it`() {
        assertEquals(
            "the service must test class names against the NAMESPACE, derived from a real class",
            NudgeIdentity.CLASS_NAMESPACE,
            NudgeAccessibilityService.OWN_CLASS_NAMESPACE
        )
        assertEquals(
            "BlockLaunchGate is pure Kotlin so its namespace is a literal; this is the assertion " +
                "that keeps the literal honest",
            NudgeIdentity.CLASS_NAMESPACE,
            BlockLaunchGate.OWN_CLASS_NAMESPACE
        )
    }

    @Test
    fun `every class name this app emits is recognised as ours`() {
        realOwnClassNames.forEach { className ->
            assertTrue(
                "$className is a class this app ships and must be recognised as ours",
                BlockLaunchGate.isOwnNudgeClass(className, NudgeIdentity.CLASS_NAMESPACE)
            )
        }
    }

    @Test
    fun `another app's window is not ours, and neither is a framework widget`() {
        listOf(
            "com.instagram.android.MainTabActivity",
            "android.widget.FrameLayout",
            "com.astraedusnudge.Imposter",
            null
        ).forEach { className ->
            assertFalse(
                "$className must not be read as one of our classes",
                BlockLaunchGate.isOwnNudgeClass(className, NudgeIdentity.CLASS_NAMESPACE)
            )
        }
    }

    @Test
    fun `the own-window clear fires for a real Kaizen window and not for another app's`() {
        assertTrue(
            "this is the branch that was dead in production: a real Nudge window must clear the " +
                "awareness overlays",
            NudgeAccessibilityService.shouldClearForOwnPackageEvent(
                eventType = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
                className = BlockLaunchGate.MAIN_APP_ACTIVITY_CLASS
            )
        )
        assertFalse(
            NudgeAccessibilityService.shouldClearForOwnPackageEvent(
                eventType = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
                className = "com.instagram.android.MainTabActivity"
            )
        )
    }

    /**
     * Production must derive the namespace from a class, not substitute the app ID merely because
     * the two configured values currently happen to match. The distinction is about provenance and
     * semantics, not a requirement that their strings differ.
     */
    @Test
    fun `the service uses the generated class namespace for own-window checks`() {
        val source = SourceScan.code(
            SourceScan.kotlinFile("com/animexdevil/kaizen/service/NudgeAccessibilityService.kt")
        )
        assertTrue(source.contains("BuildConfig::class.java.name.substringBeforeLast('.')"))
        assertTrue(source.contains("BlockLaunchGate.isOwnNudgeClass(className, OWN_CLASS_NAMESPACE)"))
        realOwnClassNames.forEach { className ->
            assertTrue(
                "$className must be recognized by the generated class namespace",
                BlockLaunchGate.isOwnNudgeClass(className, NudgeIdentity.CLASS_NAMESPACE)
            )
        }
    }

    /**
     * Rule (b) turned on this file's own fixture. [realOwnClassNames] carries one name that is
     * neither a production constant nor derived from a real class, and a prefix test cannot tell a
     * real class from a plausible-looking string: rename the overlay activity and every assertion
     * above still passes, over a class that no longer exists. So the name has to name something.
     */
    @Test
    fun `every class name in this fixture names a source file that exists`() {
        realOwnClassNames.forEach { className ->
            val relative = className.replace('.', '/') + ".kt"
            val exists = runCatching { SourceScan.kotlinFile(relative) }.isSuccess
            assertTrue(
                "$className must be a class this app really ships, not a string that merely " +
                    "starts with our namespace -- a retyped class name is the same fixture " +
                    "dishonesty that hid issue #33",
                exists
            )
        }
    }

    /**
     * The awareness overlays live inside our own namespace, so the predicate above says yes to
     * them. They must never REACH it: they are classified `AwarenessOverlay` and return before the
     * `OwnUi` branch, or a pill would order itself hidden the moment it appeared (issue #41).
     */
    @Test
    fun `the awareness overlay identity is one of our classes, and is excluded earlier`() {
        assertTrue(
            BlockLaunchGate.isOwnNudgeClass(
                AwarenessOverlayWindow.CLASS_NAME,
                NudgeIdentity.CLASS_NAMESPACE
            )
        )
        val dispatch = SourceScan.kotlinFile("com/animexdevil/kaizen/service/NudgeAccessibilityService.kt")
        val source = dispatch.readText()
        val awareness = source.indexOf("if (signal is ForegroundSignal.AwarenessOverlay)")
        val ownUi = source.indexOf("if (signal is ForegroundSignal.OwnUi)")
        assertTrue("both branches must exist", awareness > 0 && ownUi > 0)
        assertTrue(
            "the awareness-overlay return must come BEFORE the OwnUi branch, or the counter's own " +
                "window event reaches the clear that hides the counter",
            awareness < ownUi
        )
    }
}
