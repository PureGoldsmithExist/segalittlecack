package com.example.appvault.virtual

import android.content.pm.ApplicationInfo
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.entity.pm.InstallResult

/**
 * Thin wrapper over the BlackBox engine that exposes everything the UI needs to
 * create and run **multiple clones of the same app**.
 *
 * The core idea: a clone is identified by a `userId`. Installing the same
 * package under `userId = 0, 1, 2, ...` yields independent, isolated copies —
 * each with its own data directory, accounts and login state. There is no
 * hard limit other than device resources, so the user can make as many clones
 * as they want without ever creating a work profile.
 */
object CloneManager {

    private val core get() = BlackBoxCore.get()

    /** Clone slots ("users") currently known to the engine. */
    fun listCloneSlots(): List<Int> = core.users.map { it.id }

    /** Ensure a clone slot exists, creating it if necessary. */
    fun ensureSlot(userId: Int) {
        if (core.users.none { it.id == userId }) {
            core.createUser(userId)
        }
    }

    /** Delete a clone slot and everything installed in it. */
    fun deleteSlot(userId: Int) = core.deleteUser(userId)

    /**
     * Smallest free clone index for [packageName].
     * Example: if copies exist for userId 0 and 1, this returns 2 — the next clone.
     */
    fun nextCloneIndex(packageName: String): Int {
        var index = 0
        while (isCloneInstalled(packageName, index)) index++
        return index
    }

    fun isCloneInstalled(packageName: String, userId: Int): Boolean =
        core.isInstalled(packageName, userId)

    /**
     * Create a new clone of an already-installed host app.
     * Reuses the host's APK, so the user does not have to provide the file.
     */
    fun createClone(packageName: String, userId: Int): InstallResult {
        ensureSlot(userId)
        return core.installPackageAsUser(packageName, userId)
    }

    /** Launch clone [userId] of [packageName]. Returns false if it could not start. */
    fun launchClone(packageName: String, userId: Int): Boolean =
        core.launchApk(packageName, userId)

    /** Remove a single clone (one userId) of an app. */
    fun removeClone(packageName: String, userId: Int) =
        core.uninstallPackageAsUser(packageName, userId)

    /** Apps cloned into a given slot. */
    fun installedInSlot(userId: Int): List<ApplicationInfo> =
        core.getInstalledApplications(0, userId)

    /**
     * All clones of [packageName] across every slot, as a list of userIds.
     */
    fun clonesOf(packageName: String): List<Int> =
        listCloneSlots().filter { isCloneInstalled(packageName, it) }
}
