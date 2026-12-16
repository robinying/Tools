package com.robin.tools.navigation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.robin.tools.R
import com.robin.tools.core.widget.SwipeBackContainer
import com.robin.tools.feature.camera.ui.CameraMainScreen
import com.robin.tools.feature.camera.ui.cover.CoverScreen
import com.robin.tools.feature.camera.ui.edit.VideoEditScreen
import com.robin.tools.feature.camera.ui.photo.PhotoCaptureScreen
import com.robin.tools.feature.camera.ui.record.RecordScreen
import com.robin.tools.feature.camera.ui.slideshow.SlideshowScreen
import com.robin.tools.feature.camera.ui.text.TextToVideoScreen
import com.robin.tools.feature.camera.ui.trim.TrimScreen
import com.robin.tools.history.TaskHistoryRecorder

internal fun NavGraphBuilder.cameraNavGraph(
    navController: NavHostController,
    recorder: TaskHistoryRecorder
) {
    composable<AppRoute.CameraMain> {
        CameraMainWrapper(navController)
    }

    composable<AppRoute.CameraRecord> {
        CameraRecordWrapper(navController, recorder)
    }

    composable<AppRoute.CameraPhoto> {
        PhotoCaptureScreen(
            onBack = { navController.popBackStack() }
        )
    }

    composable<AppRoute.TextToVideo> {
        TextToVideoWrapper(navController, recorder)
    }

    composable<AppRoute.Slideshow> {
        SlideshowWrapper(navController, recorder)
    }

    composable<AppRoute.VideoEdit> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.VideoEdit>()
        VideoEditWrapper(navController, route.videoPath, recorder)
    }

    composable<AppRoute.VideoTrim> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.VideoTrim>()
        VideoTrimWrapper(navController, route.videoPath, recorder)
    }

    composable<AppRoute.CoverSelect> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.CoverSelect>()
        CoverSelectWrapper(navController, route.videoPath, recorder)
    }
}

@Composable
private fun CameraMainWrapper(navController: NavHostController) {
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        var pendingAction by remember { mutableStateOf<String?>(null) }

        val videoPickerLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                when (pendingAction) {
                    "edit" -> navController.navigate(AppRoute.VideoEdit(it.toString()))
                    "trim" -> navController.navigate(AppRoute.VideoTrim(it.toString()))
                    "cover" -> navController.navigate(AppRoute.CoverSelect(it.toString()))
                }
                pendingAction = null
            }
        }

        CameraMainScreen(
            onBack = { navController.popBackStack() },
            onRecord = { navController.navigate(AppRoute.CameraRecord) },
            onPhoto = { navController.navigate(AppRoute.CameraPhoto) },
            onEditVideo = {
                pendingAction = "edit"
                videoPickerLauncher.launch("video/*")
            },
            onTrimVideo = {
                pendingAction = "trim"
                videoPickerLauncher.launch("video/*")
            },
            onCoverSelect = {
                pendingAction = "cover"
                videoPickerLauncher.launch("video/*")
            },
            onTextToVideo = { navController.navigate(AppRoute.TextToVideo) },
            onSlideshow = { navController.navigate(AppRoute.Slideshow) }
        )
    }
}

@Composable
private fun CameraRecordWrapper(navController: NavHostController, recorder: TaskHistoryRecorder) {
    val title = LocalContext.current.getString(R.string.tool_record_title)
    RecordScreen(
        onBack = { navController.popBackStack() },
        onRecordingComplete = { videoPath ->
            recorder.record("camera_record", title, videoPath, videoPath, true)
            navController.navigate(AppRoute.VideoEdit(videoPath)) {
                popUpTo(AppRoute.CameraRecord) { inclusive = true }
            }
        }
    )
}

@Composable
private fun TextToVideoWrapper(navController: NavHostController, recorder: TaskHistoryRecorder) {
    val title = LocalContext.current.getString(R.string.tool_text_video_title)
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        TextToVideoScreen(
            onBack = { navController.popBackStack() },
            onGenerated = { path ->
                recorder.record("text_to_video", title, path, path, true)
                navController.navigate(AppRoute.VideoEdit(path)) {
                    popUpTo(AppRoute.TextToVideo) { inclusive = true }
                }
            }
        )
    }
}

@Composable
private fun SlideshowWrapper(navController: NavHostController, recorder: TaskHistoryRecorder) {
    val title = LocalContext.current.getString(R.string.tool_slideshow_title)
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        SlideshowScreen(
            onBack = { navController.popBackStack() },
            onGenerated = { path ->
                recorder.record("slideshow", title, path, path, true)
                navController.navigate(AppRoute.VideoEdit(path)) {
                    popUpTo(AppRoute.Slideshow) { inclusive = true }
                }
            }
        )
    }
}

@Composable
private fun VideoEditWrapper(
    navController: NavHostController,
    videoPath: String,
    recorder: TaskHistoryRecorder
) {
    val title = LocalContext.current.getString(R.string.tool_camera_edit_title)
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        VideoEditScreen(
            videoPath = videoPath,
            onBack = { navController.popBackStack() },
            onComplete = { outputPath ->
                recorder.record("camera_edit", title, outputPath, outputPath, true)
                navController.popBackStack()
            }
        )
    }
}

@Composable
private fun VideoTrimWrapper(
    navController: NavHostController,
    videoPath: String,
    recorder: TaskHistoryRecorder
) {
    val title = LocalContext.current.getString(R.string.tool_camera_trim_title)
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        TrimScreen(
            videoPath = videoPath,
            onBack = { navController.popBackStack() },
            onComplete = { outputPath ->
                recorder.record("camera_trim", title, outputPath, outputPath, true)
                navController.popBackStack()
            }
        )
    }
}

@Composable
private fun CoverSelectWrapper(
    navController: NavHostController,
    videoPath: String,
    recorder: TaskHistoryRecorder
) {
    val title = LocalContext.current.getString(R.string.tool_camera_cover_title)
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        CoverScreen(
            videoPath = videoPath,
            onBack = { navController.popBackStack() },
            onComplete = { outputPath ->
                recorder.record("camera_cover", title, outputPath, outputPath, true)
                navController.popBackStack()
            }
        )
    }
}
