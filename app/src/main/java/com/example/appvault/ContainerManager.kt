package com.example.appvault

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.LauncherApps
import android.os.Build
import android.os.UserManager
import android.util.Log
import com.example.appvault.admin.ContainerAdminReceiver
import com.example.appvault.clone.CloneContract

/**
 * Central helper for everything related to the "secure container", which is
 * implemented as an Android **managed profile** (the exact same mechanism used
 * by Samsung Knox / Secure Folder and by Shelter / Island).
 *
 * Responsibilities:
 *  - figure out whether the device can host a managed profile;
 *  - kick off provisioning from the personal side;
 *  - finish setup from inside the container (profile owner side);
 *  - expose state used by the UI.
 */
class ContainerManager(context: Context) {

    private val appContext = context.applicationContext
    private val dpm =
        appContext.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val admin = ContainerAdminReceiver.getComponentName(appContext)

    /** True when this running instance is the Profile Owner, i.e. we are *inside* the container. */
    fun isInsideContainer(): Boolean =
        dpm.isProfileOwnerApp(appContext.packageName)

    /** Can this device create a managed profile at all? */
    @Suppress("DEPRECATION")
    fun isContainerSupported(): Boolean {
        val pm = appContext.packageManager
        val hasFeature =
            pm.hasSystemFeature("android.software.managed_users")
        val notRestricted = !(appContext.getSystemService(Context.USER_SERVICE) as UserManager)
            .hasUserRestriction(UserManager.DISALLOW_ADD_MANAGED_PROFILE)
        return hasFeature && notRestricted
    }

    /**
     * From the personal profile, detect whether a managed profile already exists.
     * [LauncherApps.getProfiles] lists the personal profile plus any work profile.
     */
    fun hasContainer(): Boolean {
        if (isInsideContainer()) return true
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val launcherApps =
            appContext.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        return launcherApps.profiles.size > 1
    }

    /**
     * Builds the system provisioning intent. The caller (an Activity) should
     * launch it with `startActivityForResult`; the platform then shows the
     * confirmation dialog and creates the container.
     */
    fun buildProvisioningIntent(): Intent {
        val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).apply {
            putExtra(
                DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
                admin
            )
            putExtra(DevicePolicyManager.EXTRA_PROVISIONING_SKIP_ENCRYPTION, false)
        }
        return intent
    }

    /**
     * Runs **inside the container** when provisioning finishes. Enables the
     * profile and opens the controlled cross-profile channel that lets the
     * personal side request clones.
     */
    fun finishContainerSetup() {
        try {
            dpm.setProfileName(admin, appContext.getString(R.string.app_name))

            // Allow the personal profile to launch our clone trampoline that lives
            // in this container. These are the only cross-profile entry points we open.
            val cloneFilter = IntentFilter(CloneContract.ACTION_CLONE)
            dpm.addCrossProfileIntentFilter(
                admin,
                cloneFilter,
                DevicePolicyManager.FLAG_PARENT_CAN_ACCESS_MANAGED
            )
            val removeFilter = IntentFilter(CloneContract.ACTION_REMOVE_CONTAINER)
            dpm.addCrossProfileIntentFilter(
                admin,
                removeFilter,
                DevicePolicyManager.FLAG_PARENT_CAN_ACCESS_MANAGED
            )

            // Mark the container as ready and visible in the launcher.
            dpm.setProfileEnabled(admin)
            Log.i(TAG, "Container is enabled and ready")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to finish container setup", e)
        }
    }

    /**
     * Tears down the container. Must be executed by the profile owner instance
     * (i.e. inside the container). Wiping the managed profile removes it and all
     * cloned apps in one shot.
     */
    fun removeContainer() {
        if (!isInsideContainer()) {
            Log.w(TAG, "removeContainer() called outside the container - ignoring")
            return
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            DevicePolicyManager.WIPE_SILENTLY
        } else {
            0
        }
        dpm.wipeData(flags)
    }

    companion object {
        private const val TAG = "ContainerManager"
    }
}
