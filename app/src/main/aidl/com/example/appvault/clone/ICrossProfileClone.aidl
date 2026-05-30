package com.example.appvault.clone;

/**
 * Cross-profile interface implemented by CrossProfileCloneService.
 *
 * The container (profile owner) instance binds to the personal-profile instance
 * through DevicePolicyManager.bindDeviceAdminServiceAsUser and pulls the APK
 * splits of the app the user asked to clone.
 */
interface ICrossProfileClone {

    /** Returns the absolute APK split paths for [packageName] in the source profile. */
    String[] getApkPaths(String packageName);

    /** Opens one split file for reading and returns its descriptor. */
    ParcelFileDescriptor openApk(String absolutePath);
}
