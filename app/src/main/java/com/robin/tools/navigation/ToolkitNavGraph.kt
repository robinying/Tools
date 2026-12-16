package com.robin.tools.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.robin.tools.R
import com.robin.tools.core.widget.SwipeBackContainer
import com.robin.tools.feature.media.ui.screens.DocumentScanScreen
import com.robin.tools.feature.media.ui.viewmodel.DocumentScanViewModel
import com.robin.tools.feature.toolkit.image.ImageToolScreen
import com.robin.tools.feature.toolkit.image.ImageToolType
import com.robin.tools.feature.toolkit.image.ImageToolViewModel
import com.robin.tools.feature.toolkit.ocr.OcrToolScreen
import com.robin.tools.feature.toolkit.ocr.OcrToolViewModel
import com.robin.tools.feature.toolkit.qr.QrToolScreen
import com.robin.tools.feature.toolkit.qr.QrToolViewModel
import com.robin.tools.history.TaskHistoryRecorder

internal fun NavGraphBuilder.toolkitNavGraph(
    navController: NavHostController,
    recorder: TaskHistoryRecorder
) {
    composable<AppRoute.ImageTool> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.ImageTool>()
        ImageToolWrapper(navController, route.toolKey, route.initialUri, recorder)
    }

    composable<AppRoute.QrTool> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.QrTool>()
        QrToolWrapper(navController, route.initialText, route.initialUri, recorder)
    }

    composable<AppRoute.OcrTool> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.OcrTool>()
        OcrToolWrapper(navController, route.initialUri)
    }

    composable<AppRoute.DocumentScanner> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.DocumentScanner>()
        DocumentScannerWrapper(navController, route.initialUri, recorder)
    }
}

@Composable
private fun ImageToolWrapper(
    navController: NavHostController,
    toolKey: String,
    initialUri: String?,
    recorder: TaskHistoryRecorder
) {
    val context = LocalContext.current
    val tool = ImageToolType.fromKey(toolKey)
    val title = context.getString(tool.titleRes)
    val imageToolViewModel: ImageToolViewModel = viewModel(
        factory = ImageToolViewModel.Factory(context.applicationContext as Application)
    )
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        ImageToolScreen(
            viewModel = imageToolViewModel,
            tool = tool,
            onBack = { navController.popBackStack() },
            initialUri = initialUri,
            onSaved = { saved ->
                recorder.record(
                    toolId = "image_${tool.name.lowercase()}",
                    title = title,
                    detail = saved.displayName,
                    outputUri = saved.uri.toString(),
                    isSuccess = true
                )
            }
        )
    }
}

@Composable
private fun QrToolWrapper(
    navController: NavHostController,
    initialText: String?,
    initialUri: String?,
    recorder: TaskHistoryRecorder
) {
    val context = LocalContext.current
    val title = context.getString(R.string.tool_qr_title)
    val qrToolViewModel: QrToolViewModel = viewModel(
        factory = QrToolViewModel.Factory(context.applicationContext as Application)
    )
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        QrToolScreen(
            viewModel = qrToolViewModel,
            onBack = { navController.popBackStack() },
            initialText = initialText,
            initialUri = initialUri,
            onSaved = { saved ->
                recorder.record(
                    toolId = "qr",
                    title = title,
                    detail = saved.displayName,
                    outputUri = saved.uri.toString(),
                    isSuccess = true
                )
            }
        )
    }
}

@Composable
private fun DocumentScannerWrapper(
    navController: NavHostController,
    initialUri: String?,
    recorder: TaskHistoryRecorder
) {
    val context = LocalContext.current
    val title = context.getString(R.string.tool_document_scanner_title)
    val viewModel: DocumentScanViewModel = viewModel(
        factory = DocumentScanViewModel.Factory(context.applicationContext as Application)
    )
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        DocumentScanScreen(
            viewModel = viewModel,
            onBack = { navController.popBackStack() },
            initialUri = initialUri,
            onSaved = { saved ->
                recorder.record(
                    toolId = "document_scanner",
                    title = title,
                    detail = saved.displayName,
                    outputUri = saved.uri.toString(),
                    isSuccess = true
                )
            }
        )
    }
}

@Composable
private fun OcrToolWrapper(navController: NavHostController, initialUri: String?) {
    val context = LocalContext.current
    val ocrToolViewModel: OcrToolViewModel = viewModel(
        factory = OcrToolViewModel.Factory(context.applicationContext as Application)
    )
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        OcrToolScreen(
            viewModel = ocrToolViewModel,
            onBack = { navController.popBackStack() },
            initialUri = initialUri
        )
    }
}
