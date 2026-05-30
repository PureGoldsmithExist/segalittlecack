package com.example.appvault.clone

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.appvault.ContainerManager
import kotlinx.coroutines.launch

/**
 * Invisible entry point that lives **inside the container**. The personal
 * profile reaches it through the cross-profile intent filters opened during
 * provisioning (actions [CloneContract.ACTION_CLONE] and
 * [CloneContract.ACTION_REMOVE_CONTAINER]).
 *
 * It forwards the request to the right container-side operation and finishes.
 */
class CloneTrampolineActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        when (intent.action) {
            CloneContract.ACTION_REMOVE_CONTAINER -> {
                ContainerManager(this).removeContainer()
                finish()
            }

            CloneContract.ACTION_CLONE -> handleClone()

            else -> finish()
        }
    }

    private fun handleClone() {
        val packageName = intent.getStringExtra(CloneContract.EXTRA_PACKAGE_NAME)
        if (packageName.isNullOrBlank()) {
            finish()
            return
        }

        lifecycleScope.launch {
            val result = runCatching { AppCloner(this@CloneTrampolineActivity).clone(packageName) }
            result.onFailure {
                Toast.makeText(
                    this@CloneTrampolineActivity,
                    "Clone error: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
            finish()
        }
    }
}
