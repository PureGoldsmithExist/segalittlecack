package com.example.appvault

import android.app.Application

/**
 * Application entry point.
 *
 * The very same APK is installed twice by the platform: once in the personal
 * profile (where the launcher icon lives) and once inside the managed profile
 * container after provisioning. Both instances share this class; which side we
 * are running on is determined at runtime via [com.example.appvault.ContainerManager].
 */
class AppVaultApp : Application()
