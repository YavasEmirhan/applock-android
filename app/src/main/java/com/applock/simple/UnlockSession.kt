package com.applock.simple

/**
 * In-memory only: the app that was unlocked stays unlocked until the user leaves it
 * for something else. Nothing here persists across process death, which is intentional
 * — a fresh process should always require the PIN again.
 */
object UnlockSession {
    @Volatile
    private var unlockedPackage: String? = null

    fun isUnlocked(packageName: String): Boolean = unlockedPackage == packageName

    fun markUnlocked(packageName: String) {
        unlockedPackage = packageName
    }

    fun clear() {
        unlockedPackage = null
    }

    fun current(): String? = unlockedPackage
}
