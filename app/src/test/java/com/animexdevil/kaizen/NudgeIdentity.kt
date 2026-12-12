package com.animexdevil.kaizen

/**
 * The app's REAL identity, for tests, read off the real build instead of typed out.
 *
 * ## The trap this closes
 *
 * This app has two independently sourced Android identities with different roles; their configured
 * values may match, but callers must still use the one appropriate to the question:
 *
 * | | value | where it appears |
 * |---|---|---|
 * | `applicationId` | `com.animexdevil.kaizen` | `AccessibilityEvent.getPackageName()` |
 * | `namespace` | `com.animexdevil.kaizen` | `AccessibilityEvent.getClassName()`, every class we ship |
 *
 * [#33](https://github.com/astraedus/nudge/issues/33) is the risk of using an application package
 * value to answer a class-namespace question. Those values can diverge when either build identity
 * changes; this app currently configures them to match, so the regression guard verifies their
 * independent sources rather than requiring different text. The older unit tests supplied their
 * own matching literal and therefore could not catch a production identity drifting away from the
 * fixture. `tasks/lessons.md` (2026-09-14) records the general form: *a test that supplies its own
 * value for a production constant cannot see that the production value breaks the predicate.*
 *
 * `OwnClassNamespaceContractTest` keeps each value derived from its proper build source and checks
 * real class names against the generated class namespace; it does not rely on the two strings being
 * different, which is not required by Android.
 */
object NudgeIdentity {

    /**
     * The applicationId, i.e. what `event.packageName` carries at runtime.
     *
     * From `BuildConfig`, which the Android plugin generates from `app/build.gradle.kts`, so a
     * change to the applicationId moves this without anybody remembering to.
     */
    const val APPLICATION_ID: String = BuildConfig.APPLICATION_ID

    /**
     * The class namespace, i.e. the prefix `event.className` carries for our own windows.
     *
     * Derived from a real class in the root namespace rather than written out. `BuildConfig` is
     * generated INTO `namespace`, so `BuildConfig::class.java.name.substringBeforeLast('.')` IS the namespace
     * by construction — the same derivation production uses
     * (`NudgeAccessibilityService.OWN_CLASS_NAMESPACE`).
     */
    val CLASS_NAMESPACE: String = BuildConfig::class.java.name.substringBeforeLast('.')
}
