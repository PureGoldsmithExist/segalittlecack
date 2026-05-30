package com.example.appvault.clone

import android.content.Context
import android.content.Intent

/**
 * Helper used by the **personal profile** UI to trigger work that must happen
 * inside the container. The intents below are routed across the profile
 * boundary by the cross-profile intent filters opened during provisioning.
 */
object CloneLauncher {

    /** Asks the container to clone [packageName]. */
    fun requestClone(context: Context, packageName: String) {
        val intent = Intent(CloneContract.ACTION_CLONE).apply {
            addCategory(Intent.CATEGORY_DEFAULT)
            putExtra(CloneContract.EXTRA_PACKAGE_NAME, packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /** Asks the container to wipe itself (removes the profile and every clone). */
    fun requestRemoveContainer(context: Context) {
        val intent = Intent(CloneContract.ACTION_REMOVE_CONTAINER).apply {
            addCategory(Intent.CATEGORY_DEFAULT)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
