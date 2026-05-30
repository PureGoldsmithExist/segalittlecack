package com.example.appvault.clone

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.util.Log
import java.io.File

/**
 * Lives in the **personal profile**. The container instance binds to it across
 * the profile boundary (via DevicePolicyManager.bindDeviceAdminServiceAsUser)
 * and uses it to read the APK splits of the app being cloned.
 *
 * Only file paths reported by PackageManager for a given package can be opened,
 * so the service cannot be abused to read arbitrary files.
 */
class CrossProfileCloneService : Service() {

    private val binder = object : ICrossProfileClone.Stub() {

        override fun getApkPaths(packageName: String): Array<String> {
            val pm = packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            val splits = appInfo.splitSourceDirs ?: emptyArray()
            return (arrayOf(appInfo.sourceDir) + splits)
        }

        override fun openApk(absolutePath: String): ParcelFileDescriptor {
            // Re-validate that the path really belongs to some installed package
            // before handing out a descriptor.
            require(isKnownApkPath(absolutePath)) { "Refusing to open unknown path" }
            val file = File(absolutePath)
            return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        }
    }

    private fun isKnownApkPath(path: String): Boolean {
        val installed = packageManager.getInstalledApplications(0)
        return installed.any { info ->
            val dirs = mutableListOf(info.sourceDir)
            info.splitSourceDirs?.let { dirs.addAll(it) }
            dirs.contains(path)
        }
    }

    override fun onBind(intent: Intent?): IBinder {
        Log.d(TAG, "Cross-profile clone service bound")
        return binder
    }

    companion object {
        private const val TAG = "CrossProfileClone"
    }
}
