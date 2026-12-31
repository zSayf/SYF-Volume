package com.agentkosticka.amply.permissions

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.agentkosticka.amply.service.VolumeKeyService

internal fun Context.volumeKeyServiceEnabled(): Boolean {
    val component = ComponentName(this, VolumeKeyService::class.java)
    // Android may still be binding a service that the user already enabled.
    val enabled = runCatching {
        Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
    }.getOrNull()
    if (enabled != null) {
        return containsService(enabled, component.flattenToString(), component.flattenToShortString())
    }
    return runCatching {
        getSystemService(AccessibilityManager::class.java)
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { ComponentName.unflattenFromString(it.id) == component }
    }.getOrDefault(false)
}

internal fun containsService(enabled: String, full: String, short: String): Boolean =
    enabled.splitToSequence(':').any { it == full || it == short }

internal fun volumeKeyStatus(enabled: Boolean, connected: Boolean): String = when {
    connected -> "Accessibility connected"
    enabled -> "Enabled, waiting for Android to connect"
    else -> "Enable accessibility service"
}

data class AppPermissionState(
    val volumeKeysGranted: Boolean = false,
    val notificationPolicyGranted: Boolean = false,
    val phoneStateGranted: Boolean = false,
    val notificationsGranted: Boolean = false,
    val nearbyDevicesGranted: Boolean = false
)
