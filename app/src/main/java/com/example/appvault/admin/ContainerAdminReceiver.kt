package com.example.appvault.admin

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.appvault.ContainerManager

/**
 * Device admin receiver. After the user confirms the "managed profile"
 * provisioning dialog, the platform creates the container profile, installs a
 * second copy of this app into it, and delivers
 * [DevicePolicyManager.ACTION_PROFILE_PROVISIONING_COMPLETE] to this receiver
 * **running inside the new container**.
 *
 * At that moment this app instance is the Profile Owner of the container and is
 * allowed to manage apps within it.
 */
class ContainerAdminReceiver : DeviceAdminReceiver() {

    companion object {
        private const val TAG = "ContainerAdmin"

        /** Convenience accessor for the admin component used everywhere. */
        fun getComponentName(context: Context): ComponentName =
            ComponentName(context.applicationContext, ContainerAdminReceiver::class.java)
    }

    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        Log.i(TAG, "Container profile provisioning complete")
        ContainerManager(context).finishContainerSetup()
    }

    override fun onEnabled(context: Context, intent: Intent) {
        Log.i(TAG, "Device admin enabled")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        Log.i(TAG, "Device admin disabled")
    }
}
