package com.animexdevil.kaizen.service

import android.view.accessibility.AccessibilityNodeInfo
import com.animexdevil.kaizen.domain.apps.InAppFeature

/** Thin interface extracted for testability. */
interface InAppDetectorApi {
    fun detectFeature(packageName: String, rootNode: AccessibilityNodeInfo?): InAppFeature?
}
