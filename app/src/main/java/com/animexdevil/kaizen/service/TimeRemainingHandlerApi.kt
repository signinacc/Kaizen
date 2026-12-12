package com.animexdevil.kaizen.service

/** Thin interface extracted for testability. */
interface TimeRemainingHandlerApi {
    fun maybeUpdate(packageName: String)
    fun resetDebounce()
    fun hide()
}
