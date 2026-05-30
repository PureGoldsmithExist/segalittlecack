package com.example.appvault.applist

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appvault.R
import com.example.appvault.clone.CloneLauncher
import com.example.appvault.databinding.ActivityAppListBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Lists the launchable apps installed in the personal profile and lets the user
 * pick one to clone into the container.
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
            .filter { it != packageName } // don't offer to clone ourselves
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
        Toast.makeText(
            this,
            getString(R.string.cloning_in_progress, app.label),
            Toast.LENGTH_SHORT
        ).show()
        CloneLauncher.requestClone(this, app.packageName)
        finish()
    }
}
