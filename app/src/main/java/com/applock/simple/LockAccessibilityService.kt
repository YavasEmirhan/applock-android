package com.applock.simple

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class LockAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) return

        val lockedPackages = SecurityPrefs.getLockedPackages(this)

        if (pkg in lockedPackages) {
            if (!UnlockSession.isUnlocked(pkg)) {
                showLockScreen(pkg)
            }
        } else if (UnlockSession.current() != null && UnlockSession.current() != pkg) {
            UnlockSession.clear()
        }
    }

    private fun showLockScreen(targetPackage: String) {
        val intent = Intent(this, LockScreenActivity::class.java).apply {
            putExtra(LockScreenActivity.EXTRA_TARGET_PACKAGE, targetPackage)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
    }

    override fun onInterrupt() {}
}
