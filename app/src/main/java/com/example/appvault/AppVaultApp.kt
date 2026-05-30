package com.example.appvault

import android.app.Application
import android.content.Context
import com.example.appvault.virtual.VirtualAppConfig
import top.niunaijun.blackbox.BlackBoxCore

/**
 * Application entry point.
 *
 * AppVault runs cloned apps via the BlackBox virtualization engine. The engine
 * MUST be bootstrapped very early — in [attachBaseContext], before any other
 * code touches the framework — because it installs the framework hooks that
 * make virtualization work. The same process is reused by the engine for the
 * main UI, the engine "server" process, and the sandboxed app processes; the
 * engine itself figures out which role the current process plays.
 */
class AppVaultApp : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // Bootstrap the virtualization engine for every process of this app.
        BlackBoxCore.get().doAttachBaseContext(base, VirtualAppConfig(base.packageName))
    }

    override fun onCreate() {
        super.onCreate()
        BlackBoxCore.get().doCreate()
    }
}
