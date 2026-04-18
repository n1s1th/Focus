package com.brainrot.unrot.services

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.brainrot.unrot.ui.MindfulFrictionOverlay
import com.brainrot.unrot.ui.OverlayManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Core Accessibility Service for "The Brainrot App".
 * Responsible for intercepting dopamine-heavy app launches.
 */
class BrainrotAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    // Hardcoded blocklist for initial boilerplate
    private val blockedPackages = hashSetOf(
        "com.zhiliaoapp.musically", // TikTok
        "com.instagram.android",   // Instagram
        "com.facebook.katana",      // Facebook
        "com.twitter.android"       // X (formerly Twitter)
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Brainrot Interceptor Service Connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            
            if (blockedPackages.contains(packageName)) {
                Log.i(TAG, "Detected Rot App: $packageName. Intercepting...")
                triggerIntervenerOverlay(packageName)
            }
        }
    }

    override fun onInterrupt() {
        Log.w(TAG, "Brainrot Interceptor Service Interrupted")
    }

    private fun triggerIntervenerOverlay(targetPackage: String) {
        serviceScope.launch {
            OverlayManager.show(this@BrainrotAccessibilityService) {
                MindfulFrictionOverlay(
                    onComplete = {
                        OverlayManager.hide()
                        // User passed the friction test, let them through
                        Log.i(TAG, "User completed friction test. Allowing $targetPackage")
                    },
                    onBack = {
                        OverlayManager.hide()
                        // Send user to home screen
                        val startMain = Intent(Intent.ACTION_MAIN)
                        startMain.addCategory(Intent.CATEGORY_HOME)
                        startMain.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        startActivity(startMain)
                    }
                )
            }
        }
    }

    companion object {
        private const val TAG = "BrainrotService"
    }
}
