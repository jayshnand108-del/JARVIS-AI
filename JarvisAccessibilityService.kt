package com.jarvis.assistant

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class JarvisAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    // Gesture execution is intentionally exposed only to explicit, validated user commands.
    fun swipe(direction: String) {
        val path = Path()
        when (direction.lowercase()) {
            "up" -> { path.moveTo(500f, 1500f); path.lineTo(500f, 500f) }
            "down" -> { path.moveTo(500f, 500f); path.lineTo(500f, 1500f) }
            "left" -> { path.moveTo(900f, 900f); path.lineTo(200f, 900f) }
            "right" -> { path.moveTo(200f, 900f); path.lineTo(900f, 900f) }
            else -> return
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 350))
            .build()
        dispatchGesture(gesture, null, null)
    }
}
