package com.example.appvault.virtual

import top.niunaijun.blackbox.app.configuration.ClientConfiguration

/**
 * Host configuration handed to the BlackBox virtualization engine.
 *
 * The engine runs the cloned apps inside *our* process space (in a pool of
 * stub processes declared by the engine library), so there is no managed
 * profile and no root involved. Multiple clones of the same package are
 * represented by different `userId` values (0, 1, 2, ...).
 *
 * @param hostPackageName the package name of THIS host app (the one BlackBox
 *        runs inside of).
 */
class VirtualAppConfig(
    private val hostPackageName: String
) : ClientConfiguration() {

    override fun getHostPackageName(): String = hostPackageName

    /** Keep the engine's launcher routing so launchApk() opens cloned activities. */
    override fun isEnableLauncherActivity(): Boolean = true

    /** Background server that keeps cloned apps/services alive. */
    override fun isEnableDaemonService(): Boolean = true
}
