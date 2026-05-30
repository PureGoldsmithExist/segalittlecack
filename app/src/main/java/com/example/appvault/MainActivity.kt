package com.example.appvault

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.appvault.applist.AppListActivity
import com.example.appvault.clone.CloneLauncher
import com.example.appvault.databinding.ActivityMainBinding

/**
 * Personal-profile home screen: shows container status and lets the user
 * create the container, clone apps into it, or remove it.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val container by lazy { ContainerManager(this) }

    private val provisioningLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            Toast.makeText(this, R.string.status_ready, Toast.LENGTH_SHORT).show()
        }
        refreshUi()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.createContainerButton.setOnClickListener { onCreateContainer() }
        binding.openAppsButton.setOnClickListener { onOpenApps() }
        binding.removeContainerButton.setOnClickListener { onRemoveContainer() }
    }

    override fun onResume() {
        super.onResume()
        refreshUi()
    }

    private fun refreshUi() {
        val supported = container.isContainerSupported()
        val exists = container.hasContainer()

        binding.statusText.setText(
            when {
                !supported -> R.string.status_unsupported
                exists -> R.string.status_ready
                else -> R.string.status_not_created
            }
        )

        binding.createContainerButton.isEnabled = supported && !exists
        binding.openAppsButton.isEnabled = supported && exists
        binding.removeContainerButton.isEnabled = supported && exists
    }

    private fun onCreateContainer() {
        if (!container.isContainerSupported()) {
            Toast.makeText(this, R.string.status_unsupported, Toast.LENGTH_LONG).show()
            return
        }
        provisioningLauncher.launch(container.buildProvisioningIntent())
    }

    private fun onOpenApps() {
        if (!container.hasContainer()) {
            Toast.makeText(this, R.string.container_missing, Toast.LENGTH_SHORT).show()
            return
        }
        startActivity(Intent(this, AppListActivity::class.java))
    }

    private fun onRemoveContainer() {
        CloneLauncher.requestRemoveContainer(this)
        // The container wipes itself asynchronously; refresh shortly after.
        binding.root.postDelayed({ refreshUi() }, 1500)
    }
}
