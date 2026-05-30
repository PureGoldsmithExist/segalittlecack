package com.example.appvault.clone

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.util.Log
import android.widget.Toast

/**
 * Receives PackageInstaller status callbacks for sessions committed by
 * [AppCloner]. Lives inside the container.
 */
class InstallResultReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(
            PackageInstaller.EXTRA_STATUS,
            PackageInstaller.STATUS_FAILURE
        )
        val pkg = intent.getStringExtra(PackageInstaller.EXTRA_PACKAGE_NAME) ?: "app"

        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                // The system needs explicit user confirmation for the install.
                @Suppress("DEPRECATION")
                val confirmIntent = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
                confirmIntent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                confirmIntent?.let { context.startActivity(it) }
            }

            PackageInstaller.STATUS_SUCCESS -> {
                Log.i(TAG, "Cloned $pkg successfully")
                Toast.makeText(context, "Cloned: $pkg", Toast.LENGTH_SHORT).show()
            }

            else -> {
                val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                Log.e(TAG, "Clone failed for $pkg: $msg")
                Toast.makeText(context, "Clone failed: $msg", Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        private const val TAG = "InstallResult"
    }
}
