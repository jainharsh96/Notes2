package com.notes.shared.coreUi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

private object JvmNotificationPermissionState : NotificationPermissionState {
    override val isGranted: Boolean = true
    override fun requestPermission() = Unit
}

@Composable
actual fun rememberNotificationPermissionState(): NotificationPermissionState =
    remember { JvmNotificationPermissionState }
