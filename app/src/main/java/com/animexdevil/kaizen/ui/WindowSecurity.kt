package com.animexdevil.kaizen.ui

import android.app.Activity
import android.view.WindowManager

/** Prevents screenshots, screen recording, and recent-task thumbnails for privacy-sensitive UI. */
fun Activity.enableScreenshotProtection() {
    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
}
