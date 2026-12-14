package com.example.permissions

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

enum class MicPermissionState {
    NOT_REQUESTED,
    GRANTED,
    DENIED_CAN_RETRY,
    PERMANENTLY_DENIED,
}

object PermissionManager {

    const val MIC_PERMISSION = Manifest.permission.RECORD_AUDIO

    fun hasMicrophonePermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            MIC_PERMISSION,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun resolveMicPermissionState(
        activity: Activity?,
        hasPromptedBefore: Boolean,
    ): MicPermissionState {
        if (activity == null) return MicPermissionState.NOT_REQUESTED
        if (hasMicrophonePermission(activity)) {
            return MicPermissionState.GRANTED
        }
        if (!hasPromptedBefore) {
            return MicPermissionState.NOT_REQUESTED
        }
        val shouldShowRationale =
            ActivityCompat.shouldShowRequestPermissionRationale(activity, MIC_PERMISSION)
        return if (shouldShowRationale) {
            MicPermissionState.DENIED_CAN_RETRY
        } else {
            MicPermissionState.PERMANENTLY_DENIED
        }
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
