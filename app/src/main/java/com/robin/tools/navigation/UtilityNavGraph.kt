package com.robin.tools.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.robin.tools.R
import com.robin.tools.core.widget.SwipeBackContainer
import com.robin.tools.feature.ebook.ui.ConversionState
import com.robin.tools.feature.ebook.ui.ConversionViewModel
import com.robin.tools.feature.ebook.ui.MainScreen as EbookScreen
import com.robin.tools.feature.face.ui.FaceBlurScreen
import com.robin.tools.feature.face.ui.FaceBlurViewModel
import com.robin.tools.feature.face.ui.FaceCompareScreen
import com.robin.tools.feature.face.ui.FaceCompareViewModel
import com.robin.tools.feature.face.ui.FaceGroupScreen
import com.robin.tools.feature.face.ui.FaceGroupViewModel
import com.robin.tools.feature.face.ui.IdPhotoScreen
import com.robin.tools.feature.face.ui.IdPhotoViewModel
import com.robin.tools.feature.lightlux.data.AppDatabase
import com.robin.tools.feature.lightlux.data.LightRepository
import com.robin.tools.feature.lightlux.data.MainViewModel
import com.robin.tools.feature.lightlux.data.SnapshotListViewModel
import com.robin.tools.feature.lightlux.presentation.LightLuxScreen
import com.robin.tools.feature.storage.data.StorageBenchViewModel
import com.robin.tools.feature.storage.data.StorageCleanupViewModel
import com.robin.tools.feature.storage.presentation.StorageBenchScreen
import com.robin.tools.feature.storage.presentation.StorageCleanupScreen
import com.robin.tools.history.TaskHistoryRecorder
import com.robin.tools.history.TaskHistoryViewModel
import com.robin.tools.ui.screens.ShareEntryScreen
import com.robin.tools.ui.screens.TaskHistoryScreen
import kotlinx.coroutines.flow.drop

internal fun NavGraphBuilder.utilityNavGraph(
    navController: NavHostController,
    recorder: TaskHistoryRecorder,
    historyViewModel: TaskHistoryViewModel
) {
    composable<AppRoute.Ebook> {
        EbookWrapper(navController, recorder)
    }

    composable<AppRoute.LightLux> {
        LightLuxWrapper(navController)
    }

    composable<AppRoute.FaceCompare> {
        FaceCompareWrapper(navController)
    }

    composable<AppRoute.FaceBlur> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.FaceBlur>()
        FaceBlurWrapper(navController, route.initialUri, recorder)
    }

    composable<AppRoute.FaceIdPhoto> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.FaceIdPhoto>()
        FaceIdPhotoWrapper(navController, route.initialUri, recorder)
    }

    composable<AppRoute.FaceGroup> {
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            val context = LocalContext.current
            val groupViewModel: FaceGroupViewModel = viewModel(
                factory = FaceGroupViewModel.Factory(
                    context.applicationContext as Application
                )
            )
            FaceGroupScreen(
                viewModel = groupViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }

    composable<AppRoute.StorageBench> {
        StorageBenchWrapper(navController)
    }

    composable<AppRoute.StorageCleanup> {
        StorageCleanupWrapper(navController)
    }

    composable<AppRoute.TaskHistory> {
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            TaskHistoryScreen(
                viewModel = historyViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }

    composable<AppRoute.ShareEntry> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.ShareEntry>()
        ShareEntryWrapper(navController, route.uri, route.mimeType, route.text)
    }
}

@Composable
private fun EbookWrapper(navController: NavHostController, recorder: TaskHistoryRecorder) {
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        val context = LocalContext.current
        val title = context.getString(R.string.tool_ebook_title)
        val ebookViewModel: ConversionViewModel = viewModel(
            factory = ConversionViewModel.Factory(context.applicationContext)
        )
        LaunchedEffect(ebookViewModel) {
            ebookViewModel.uiState.drop(1).collect { state ->
                when (state) {
                    is ConversionState.Success -> recorder.record(
                        toolId = "ebook",
                        title = title,
                        detail = state.publicUri.toString(),
                        outputUri = state.publicUri.toString(),
                        isSuccess = true
                    )
                    is ConversionState.Error -> recorder.record(
                        toolId = "ebook",
                        title = title,
                        detail = state.message,
                        isSuccess = false
                    )
                    else -> Unit
                }
            }
        }
        EbookScreen(
            viewModel = ebookViewModel,
            onBack = { navController.popBackStack() }
        )
    }
}

@Composable
private fun LightLuxWrapper(navController: NavHostController) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context.applicationContext) }
    val repo = remember { LightRepository(db.lightEntryDao()) }
    val application = remember { context.applicationContext as Application }
    val lightMainViewModel: MainViewModel = viewModel(
        factory = MainViewModel.Factory(application, repo)
    )
    val lightSnapshotViewModel: SnapshotListViewModel = viewModel(
        factory = SnapshotListViewModel.Factory(repo)
    )
    LightLuxScreen(
        mainViewModel = lightMainViewModel,
        snapshotViewModel = lightSnapshotViewModel,
        onBack = { navController.popBackStack() }
    )
}

@Composable
private fun FaceCompareWrapper(navController: NavHostController) {
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        val context = LocalContext.current
        val faceViewModel: FaceCompareViewModel = viewModel(
            factory = FaceCompareViewModel.Factory(context.applicationContext)
        )
        FaceCompareScreen(
            viewModel = faceViewModel,
            onBack = { navController.popBackStack() }
        )
    }
}

@Composable
private fun FaceBlurWrapper(
    navController: NavHostController,
    initialUri: String?,
    recorder: TaskHistoryRecorder
) {
    val context = LocalContext.current
    val title = context.getString(R.string.tool_face_blur_title)
    val viewModel: FaceBlurViewModel = viewModel(
        factory = FaceBlurViewModel.Factory(context.applicationContext as Application)
    )
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        FaceBlurScreen(
            viewModel = viewModel,
            onBack = { navController.popBackStack() },
            initialUri = initialUri,
            onSaved = { saved ->
                recorder.record(
                    toolId = "face_blur",
                    title = title,
                    detail = "${saved.displayName} · ${viewModel.uiState.value.faceCount} faces",
                    outputUri = saved.uri.toString(),
                    isSuccess = true
                )
            }
        )
    }
}

@Composable
private fun FaceIdPhotoWrapper(
    navController: NavHostController,
    initialUri: String?,
    recorder: TaskHistoryRecorder
) {
    val context = LocalContext.current
    val title = context.getString(R.string.tool_face_id_photo_title)
    val viewModel: IdPhotoViewModel = viewModel(
        factory = IdPhotoViewModel.Factory(context.applicationContext as Application)
    )
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        IdPhotoScreen(
            viewModel = viewModel,
            onBack = { navController.popBackStack() },
            initialUri = initialUri,
            onSaved = { saved ->
                recorder.record(
                    toolId = "face_id_photo",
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
private fun StorageBenchWrapper(navController: NavHostController) {
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        val context = LocalContext.current
        val storageViewModel: StorageBenchViewModel = viewModel(
            factory = StorageBenchViewModel.Factory(context.applicationContext as Application)
        )
        StorageBenchScreen(
            viewModel = storageViewModel,
            onBack = { navController.popBackStack() }
        )
    }
}

@Composable
private fun StorageCleanupWrapper(navController: NavHostController) {
    val context = LocalContext.current
    val viewModel: StorageCleanupViewModel = viewModel(
        factory = StorageCleanupViewModel.Factory(context.applicationContext as Application)
    )
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        StorageCleanupScreen(
            viewModel = viewModel,
            onBack = { navController.popBackStack() }
        )
    }
}

@Composable
private fun ShareEntryWrapper(
    navController: NavHostController,
    uri: String?,
    mimeType: String?,
    text: String?
) {
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        ShareEntryScreen(
            uri = uri,
            mimeType = mimeType,
            text = text,
            onBack = { navController.popBackStack() },
            onCompression = { type, initialUri ->
                navController.navigate(AppRoute.Compression(type, initialUri))
            },
            onImageTool = { toolKey, initialUri ->
                navController.navigate(AppRoute.ImageTool(toolKey, initialUri))
            },
            onQr = { initialText, initialUri ->
                navController.navigate(AppRoute.QrTool(initialText, initialUri))
            },
            onOcr = { initialUri ->
                navController.navigate(AppRoute.OcrTool(initialUri))
            },
            onAudioTrim = { initialUri ->
                navController.navigate(AppRoute.AudioTrim(initialUri))
            },
            onFaceBlur = { initialUri ->
                navController.navigate(AppRoute.FaceBlur(initialUri))
            },
            onFaceIdPhoto = { initialUri ->
                navController.navigate(AppRoute.FaceIdPhoto(initialUri))
            },
            onDocumentScanner = { initialUri ->
                navController.navigate(AppRoute.DocumentScanner(initialUri))
            },
            onVideoCustomCompress = { initialUri ->
                navController.navigate(AppRoute.VideoCustomCompress(initialUri))
            },
            onAudioConcat = {
                navController.navigate(AppRoute.AudioConcat())
            },
            onVideoBgm = { initialVideoUri ->
                navController.navigate(AppRoute.VideoBgm(initialVideoUri))
            },
            onVideoPip = { initialMainUri ->
                navController.navigate(AppRoute.VideoPip(initialMainUri))
            },
            onVideoSpeedCustom = { initialUri ->
                navController.navigate(AppRoute.VideoSpeedCustom(initialUri))
            },
            onFrameExtract = { initialUri ->
                navController.navigate(AppRoute.FrameExtract(initialUri))
            }
        )
    }
}
