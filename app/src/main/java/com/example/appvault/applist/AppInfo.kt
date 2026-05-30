package com.example.appvault.applist

import android.graphics.drawable.Drawable

/** A launchable, user-installed app the user may pick to clone. */
data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable
)
