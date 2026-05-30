package com.example.appvault.clone

/** Shared constants used by the cross-profile cloning flow. */
object CloneContract {
    /** Custom action the personal profile fires to reach the container trampoline. */
    const val ACTION_CLONE = "com.example.appvault.action.CLONE"

    /** Custom action the personal profile fires to tear the container down. */
    const val ACTION_REMOVE_CONTAINER = "com.example.appvault.action.REMOVE_CONTAINER"

    /** Extra carrying the package name of the app to clone. */
    const val EXTRA_PACKAGE_NAME = "com.example.appvault.extra.PACKAGE_NAME"

    /** Action used for PackageInstaller status callbacks. */
    const val ACTION_INSTALL_RESULT = "com.example.appvault.action.INSTALL_RESULT"
}
