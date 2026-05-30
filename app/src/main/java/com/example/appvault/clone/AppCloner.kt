package com.example.appvault.clone

import android.app.PendingIntent
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageInstaller
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.os.UserHandle
import android.util.Log
import com.example.appvault.admin.ContainerAdminReceiver
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Runs **inside the container** (profile owner). Pulls an app's APK splits from
 * the personal profile and installs them into the container, producing an
 * isolated clone.
 */
class AppCloner(context: Context) {

    private val appContext = context.applicationContext
    private val dpm =
        appContext.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val admin = ContainerAdminReceiver.getComponentName(appContext)

    /**
     * Clones [packageName] into this container.
     * Throws on any failure so the caller can surface a message.
     */
    suspend fun clone(packageName: String) {
        check(dpm.isProfileOwnerApp(appContext.packageName)) {
            "clone() must run inside the container (profile owner)"
        }

        val (connection, service) = bindToPersonalProfile()
        try {
            val apkPaths = service.getApkPaths(packageName)
            require(apkPaths.isNotEmpty()) { "No APK found for $packageName" }
            installSplits(packageName, service, apkPaths)
        } finally {
            runCatching { appContext.unbindService(connection) }
        }
    }

    /** Binds to [CrossProfileCloneService] living in the parent (personal) profile. */
    private suspend fun bindToPersonalProfile(): Pair<ServiceConnection, ICrossProfileClone> =
        suspendCancellableCoroutine { cont ->
            val targetUser: UserHandle = dpm.getBindDeviceAdminTargetUsers(admin).firstOrNull()
                ?: run {
                    cont.resumeWithException(IllegalStateException("No parent profile to bind to"))
                    return@suspendCancellableCoroutine
                }

            val intent = Intent().apply {
                component = ComponentName(
                    appContext.packageName,
                    CrossProfileCloneService::class.java.name
                )
            }

            val connection = object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                    cont.resume(this to ICrossProfileClone.Stub.asInterface(binder))
                }

                override fun onServiceDisconnected(name: ComponentName?) {
                    Log.w(TAG, "Cross-profile service disconnected")
                }
            }

            val bound = dpm.bindDeviceAdminServiceAsUser(
                admin,
                intent,
                connection,
                Context.BIND_AUTO_CREATE,
                targetUser
            )
            if (!bound) {
                cont.resumeWithException(IllegalStateException("Unable to bind across profiles"))
            }
            cont.invokeOnCancellation { runCatching { appContext.unbindService(connection) } }
        }

    private fun installSplits(
        packageName: String,
        service: ICrossProfileClone,
        apkPaths: Array<String>
    ) {
        val installer = appContext.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(
            PackageInstaller.SessionParams.MODE_FULL_INSTALL
        ).apply { setAppPackageName(packageName) }

        val sessionId = installer.createSession(params)
        installer.openSession(sessionId).use { session ->
            apkPaths.forEachIndexed { index, path ->
                val pfd: ParcelFileDescriptor = service.openApk(path)
                ParcelFileDescriptor.AutoCloseInputStream(pfd).use { input ->
                    session.openWrite("split_$index.apk", 0, -1).use { output ->
                        input.copyTo(output)
                        session.fsync(output)
                    }
                }
            }
            session.commit(buildStatusSender(sessionId).intentSender)
        }
        Log.i(TAG, "Install session $sessionId committed for $packageName")
    }

    private fun buildStatusSender(sessionId: Int): PendingIntent {
        val intent = Intent(CloneContract.ACTION_INSTALL_RESULT)
            .setPackage(appContext.packageName)
        return PendingIntent.getBroadcast(
            appContext,
            sessionId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    companion object {
        private const val TAG = "AppCloner"
    }
}
