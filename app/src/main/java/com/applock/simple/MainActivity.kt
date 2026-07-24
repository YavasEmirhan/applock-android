package com.applock.simple

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.applock.simple.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var lockedPackages: MutableSet<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lockedPackages = SecurityPrefs.getLockedPackages(this)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = AppListAdapter(loadInstalledApps(), lockedPackages) { app, isChecked ->
            onAppToggled(app, isChecked)
        }

        binding.enableAccessibilityButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        binding.setPinButton.setOnClickListener {
            startActivity(Intent(this, SetPinActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        binding.accessibilityWarning.visibility =
            if (isAccessibilityServiceEnabled()) View.GONE else View.VISIBLE
    }

    private fun onAppToggled(app: AppInfo, isChecked: Boolean) {
        if (isChecked && !SecurityPrefs.hasPin(this)) {
            AlertDialog.Builder(this)
                .setTitle(R.string.pin_required_title)
                .setMessage(R.string.pin_required_message)
                .setPositiveButton(R.string.set_pin) { _, _ ->
                    startActivity(Intent(this, SetPinActivity::class.java))
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
            binding.recyclerView.adapter?.notifyDataSetChanged()
            return
        }

        if (isChecked) lockedPackages.add(app.packageName) else lockedPackages.remove(app.packageName)
        SecurityPrefs.setLockedPackages(this, lockedPackages)
    }

    private fun loadInstalledApps(): List<AppInfo> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)

        return resolveInfos
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .map {
                AppInfo(
                    packageName = it.activityInfo.packageName,
                    label = it.loadLabel(pm).toString(),
                    icon = it.loadIcon(pm)
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expectedComponentName = "$packageName/${LockAccessibilityService::class.java.name}"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            if (splitter.next().equals(expectedComponentName, ignoreCase = true)) return true
        }
        return false
    }
}
