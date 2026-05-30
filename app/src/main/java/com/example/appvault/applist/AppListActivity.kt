package com.example.appvault.applist

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appvault.R
import com.example.appvault.databinding.ActivityAppListBinding
import com.example.appvault.virtual.CloneManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Lists installed apps. Tapping one creates the *next* clone of it (a new
 * isolated copy) inside the virtualization engine and launches it. The same
 * app can be cloned again and again — each tap adds another instance.
 */
class AppListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppListBinding
    private val adapter = AppListAdapter(::onAppSelected)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = getString(R.string.title_app_list)
        binding.appRecycler.layoutManager = LinearLayoutManager(this)
        binding.appRecycler.adapter = adapter

        loadApps()
    }

    private fun loadApps() {
        binding.loading.visibility = View.VISIBLE
        lifecycleScope.launch {
            val apps = withContext(Dispatchers.Default) { queryLaunchableApps() }
            adapter.submit(apps)
            binding.loading.visibility = View.GONE
        }
    }

    private fun queryLaunchableApps(): List<AppInfo> {
        val pm = packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(launcherIntent, 0)

        return resolved.asSequence()
            .map { it.activityInfo.packageName }
            .distinct()
            .filter { it != packageName } // don't clone ourselves
            .mapNotNull { pkg ->
                runCatching {
                    val info = pm.getApplicationInfo(pkg, 0)
                    AppInfo(
                        packageName = pkg,
                        label = pm.getApplicationLabel(info).toString(),
                        icon = pm.getApplicationIcon(info)
                    )
                }.getOrNull()
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun onAppSelected(app: AppInfo) {
        val existing = runCatching { CloneManager.clonesOf(app.packageName) }.getOrDefault(emptyList())
        if (existing.isEmpty()) {
            cloneAndLaunch(app)
        } else {
            // Offer to open an existing clone or add a new one.
            val labels = existing.map { getString(R.string.open_clone_n, it) } +
                getString(R.string.add_new_clone)
            AlertDialog.Builder(this)
                .setTitle(app.label)
                .setItems(labels.toTypedArray()) { _, which ->
                    if (which < existing.size) {
                        launchClone(app, existing[which])
                    } else {
                        cloneAndLaunch(app)
                    }
                }
                .show()
        }
    }

    private fun cloneAndLaunch(app: AppInfo) {
        val userId = CloneManager.nextCloneIndex(app.packageName)
        Toast.makeText(
            this,
            getString(R.string.cloning_in_progress, app.label, userId),
            Toast.LENGTH_SHORT
        ).show()

        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                CloneManager.createClone(app.packageName, userId)
            }
            if (result.success) {
                launchClone(app, userId)
            } else {
                Toast.makeText(
                    this@AppListActivity,
                    getString(R.string.clone_failed, app.label, result.msg ?: "unknown"),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun launchClone(app: AppInfo, userId: Int) {
        val ok = CloneManager.launchClone(app.packageName, userId)
        if (!ok) {
            Toast.makeText(this, R.string.launch_failed, Toast.LENGTH_SHORT).show()
        }
    }
}
