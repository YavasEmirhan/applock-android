package com.applock.simple

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.applock.simple.databinding.ActivityLockScreenBinding

class LockScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLockScreenBinding
    private var targetPackage: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLockScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        targetPackage = intent.getStringExtra(EXTRA_TARGET_PACKAGE)
        val appLabel = targetPackage?.let {
            runCatching {
                packageManager.getApplicationLabel(packageManager.getApplicationInfo(it, 0)).toString()
            }.getOrNull()
        } ?: getString(R.string.app_name)
        binding.lockedAppName.text = getString(R.string.locked_app_label, appLabel)

        binding.unlockButton.setOnClickListener { attemptUnlock() }
        binding.pinInput.setOnEditorActionListener { _, _, _ ->
            attemptUnlock()
            true
        }
    }

    private fun attemptUnlock() {
        val pin = binding.pinInput.text.toString()
        if (SecurityPrefs.verifyPin(this, pin)) {
            targetPackage?.let { UnlockSession.markUnlocked(it) }
            finish()
        } else {
            binding.errorText.visibility = View.VISIBLE
            binding.pinInput.text?.clear()
            binding.root.startAnimation(AnimationUtils.loadAnimation(this, R.anim.shake))
        }
    }

    override fun onBackPressed() {
        goHome()
    }

    private fun goHome() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    companion object {
        const val EXTRA_TARGET_PACKAGE = "extra_target_package"
    }
}
