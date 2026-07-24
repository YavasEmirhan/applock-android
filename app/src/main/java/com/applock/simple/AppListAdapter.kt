package com.applock.simple

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.applock.simple.databinding.ItemAppBinding

class AppListAdapter(
    private val apps: List<AppInfo>,
    private val lockedPackages: MutableSet<String>,
    private val onToggle: (AppInfo, Boolean) -> Unit
) : RecyclerView.Adapter<AppListAdapter.AppViewHolder>() {

    inner class AppViewHolder(val binding: ItemAppBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val binding = ItemAppBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AppViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        val app = apps[position]
        holder.binding.appIcon.setImageDrawable(app.icon)
        holder.binding.appName.text = app.label

        holder.binding.appCheckbox.setOnCheckedChangeListener(null)
        holder.binding.appCheckbox.isChecked = lockedPackages.contains(app.packageName)
        holder.binding.appCheckbox.setOnCheckedChangeListener { _, isChecked ->
            onToggle(app, isChecked)
        }
        holder.binding.root.setOnClickListener {
            holder.binding.appCheckbox.toggle()
        }
    }

    override fun getItemCount(): Int = apps.size
}
