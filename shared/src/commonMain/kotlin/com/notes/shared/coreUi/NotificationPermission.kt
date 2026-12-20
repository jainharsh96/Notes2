package com.notes.shared.coreUi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable

@Stable
interface NotificationPermissionState {
    val isGranted: Boolean

    /**
     * Shows the system notification permission prompt. If the system will no longer show the prompt
     * (e.g. permission permanently denied), opens the app's notification settings instead.
     */
    fun requestPermission()
}

/**
 * Returns a platform-backed [NotificationPermissionState] that is re-evaluated whenever the screen resumes.
 */
@Composable
expect fun rememberNotificationPermissionState(): NotificationPermissionState
