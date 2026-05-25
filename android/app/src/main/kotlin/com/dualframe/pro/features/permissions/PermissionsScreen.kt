package com.dualframe.pro.features.permissions

import android.Manifest
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.*
import com.dualframe.pro.ui.theme.*

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionsScreen(onPermissionsGranted: () -> Unit) {
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val audioPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    val storagePermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberPermissionState(Manifest.permission.READ_MEDIA_VIDEO)
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        null
    } else {
        rememberPermissionState(Manifest.permission.WRITE_EXTERNAL_STORAGE)
    }

    val allGranted = cameraPermission.status.isGranted &&
            audioPermission.status.isGranted &&
            (storagePermission == null || storagePermission.status.isGranted)

    LaunchedEffect(allGranted) {
        if (allGranted) onPermissionsGranted()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Permissions Required",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "DualFrame Pro needs these permissions to work.",
            color = TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(40.dp))

        PermissionItem(
            icon = Icons.Outlined.CameraAlt,
            title = "Camera",
            description = "Required to record video from both cameras.",
            isGranted = cameraPermission.status.isGranted,
        )
        Spacer(modifier = Modifier.height(16.dp))
        PermissionItem(
            icon = Icons.Outlined.Mic,
            title = "Microphone",
            description = "Required to record audio with your video.",
            isGranted = audioPermission.status.isGranted,
        )
        if (storagePermission != null) {
            Spacer(modifier = Modifier.height(16.dp))
            PermissionItem(
                icon = Icons.Outlined.Folder,
                title = "Storage",
                description = "Required to save your recordings.",
                isGranted = storagePermission.status.isGranted,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                if (!cameraPermission.status.isGranted) cameraPermission.launchPermissionRequest()
                else if (!audioPermission.status.isGranted) audioPermission.launchPermissionRequest()
                else storagePermission?.launchPermissionRequest()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !allGranted,
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = if (allGranted) "All permissions granted ✓" else "Grant Permissions",
                color = Background,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun PermissionItem(
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isGranted) Primary else TextSecondary,
                modifier = Modifier.size(32.dp),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(text = description, color = TextSecondary, fontSize = 12.sp)
            }
            if (isGranted) {
                Text(text = "✓", color = Primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
