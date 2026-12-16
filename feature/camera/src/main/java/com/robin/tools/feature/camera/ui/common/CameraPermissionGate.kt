package com.robin.tools.feature.camera.ui.common

import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import com.robin.tools.core.ui.Dimension
import com.robin.tools.core.ui.EmptyState
import com.robin.tools.core.ui.ToolsTopAppBar
import com.robin.tools.feature.camera.R

/**
 * Ensures all [permissions] are granted before rendering camera content.
 * Used by standalone camera screens (record/photo) when entered directly
 * without going through [com.robin.tools.feature.camera.ui.CameraMainScreen].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CameraPermissionGate(
    permissions: Array<String>,
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    var granted by remember(permissions) {
        mutableStateOf(
            permissions.all { perm ->
                ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        granted = permissions.all { perm ->
            results[perm] == true ||
                ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    LaunchedEffect(permissions) {
        if (!granted) {
            launcher.launch(permissions)
        }
    }

    if (granted) {
        content()
    } else {
        Scaffold(
            topBar = {
                ToolsTopAppBar(
                    title = title,
                    onBack = onBack,
                    backContentDescription = stringResource(R.string.record_back)
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    icon = Icons.Default.Videocam,
                    title = stringResource(R.string.camera_permission_title),
                    description = stringResource(R.string.camera_permission_desc),
                    actionLabel = stringResource(R.string.grant_permission),
                    onAction = { launcher.launch(permissions) },
                    modifier = Modifier.padding(horizontal = Dimension.pageHorizontal)
                )
            }
        }
    }
}
