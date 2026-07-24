package com.applock.simple

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.applock.simple.databinding.ActivitySetPinBinding

class SetPinActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySetPinBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySetPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.saveButton.setOnClickListener {
            val pin = binding.pinInput.text.toString()
            val confirmPin = binding.confirmPinInput.text.toString()

            if (pin.length < 4) {
                showError(getString(R.string.pin_too_short))
                return@setOnClickListener
            }
            if (pin != confirmPin) {
                showError(getString(R.string.pin_mismatch))
                return@setOnClickListener
            }

            SecurityPrefs.setPin(this, pin)
            Toast.makeText(this, R.string.pin_saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun showError(message: String) {
        binding.errorText.text = message
        binding.errorText.visibility = View.VISIBLE
    }
}
