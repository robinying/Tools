package com.robin.tools.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.robin.tools.core.widget.SwipeBackContainer
import com.robin.tools.feature.media.data.CompressionType
import com.robin.tools.feature.media.ui.screens.AudioConcatScreen
import com.robin.tools.feature.media.ui.screens.AudioRecorderScreen
import com.robin.tools.feature.media.ui.screens.AudioTrimScreen
import com.robin.tools.feature.media.ui.screens.CompressionScreen
import com.robin.tools.feature.media.ui.screens.FilterScreen
import com.robin.tools.feature.media.ui.screens.FrameExtractScreen
import com.robin.tools.feature.media.ui.screens.MainScreen as MediaMainScreen
import com.robin.tools.feature.media.ui.screens.VideoBgmScreen
import com.robin.tools.feature.media.ui.screens.VideoCustomCompressScreen
import com.robin.tools.feature.media.ui.screens.VideoPipScreen
import com.robin.tools.feature.media.ui.screens.VideoSpeedCustomScreen
import com.robin.tools.feature.media.ui.viewmodel.AudioRecorderViewModel
import com.robin.tools.feature.media.ui.viewmodel.CompressionViewModel
import com.robin.tools.feature.media.ui.viewmodel.FrameExtractViewModel

internal fun NavGraphBuilder.mediaNavGraph(navController: NavHostController) {
    composable<AppRoute.MediaMain> {
        MediaMainWrapper(navController)
    }

    composable<AppRoute.Compression> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.Compression>()
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            CompressionScreen(
                type = route.type,
                onBack = { navController.popBackStack() },
                initialUri = route.initialUri
            )
        }
    }

    composable<AppRoute.Filter> {
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            FilterScreen(onBack = { navController.popBackStack() })
        }
    }

    composable<AppRoute.AudioTrim> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.AudioTrim>()
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            val viewModel: CompressionViewModel = viewModel()
            AudioTrimScreen(
                onBack = { navController.popBackStack() },
                viewModel = viewModel,
                initialUri = route.initialUri
            )
        }
    }

    composable<AppRoute.VideoCustomCompress> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.VideoCustomCompress>()
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            val viewModel: CompressionViewModel = viewModel()
            VideoCustomCompressScreen(
                onBack = { navController.popBackStack() },
                viewModel = viewModel,
                initialUri = route.initialUri
            )
        }
    }

    composable<AppRoute.AudioConcat> {
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            AudioConcatScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() }
            )
        }
    }

    composable<AppRoute.VideoBgm> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.VideoBgm>()
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            VideoBgmScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() },
                initialVideoUri = route.initialVideoUri
            )
        }
    }

    composable<AppRoute.VideoPip> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.VideoPip>()
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            VideoPipScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() },
                initialMainUri = route.initialMainUri
            )
        }
    }

    composable<AppRoute.VideoSpeedCustom> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.VideoSpeedCustom>()
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            VideoSpeedCustomScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() },
                initialUri = route.initialUri
            )
        }
    }

    composable<AppRoute.FrameExtract> { backStackEntry ->
        val route = backStackEntry.toRoute<AppRoute.FrameExtract>()
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            val context = LocalContext.current
            val frameViewModel: FrameExtractViewModel = viewModel(
                factory = FrameExtractViewModel.Factory(
                    context.applicationContext as Application
                )
            )
            FrameExtractScreen(
                viewModel = frameViewModel,
                onBack = { navController.popBackStack() },
                initialUri = route.initialUri
            )
        }
    }

    composable<AppRoute.AudioRecorder> {
        SwipeBackContainer(onBack = { navController.popBackStack() }) {
            val context = LocalContext.current
            val recorderViewModel: AudioRecorderViewModel = viewModel(
                factory = AudioRecorderViewModel.Factory(
                    context.applicationContext as Application
                )
            )
            AudioRecorderScreen(
                viewModel = recorderViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun MediaMainWrapper(navController: NavHostController) {
    SwipeBackContainer(onBack = { navController.popBackStack() }) {
        MediaMainScreen(
            onVideoCompressClick = { navController.navigate(AppRoute.Compression(CompressionType.VIDEO)) },
            onImageCompressClick = { navController.navigate(AppRoute.Compression(CompressionType.IMAGE)) },
            onGifConvertClick = { navController.navigate(AppRoute.Compression(CompressionType.GIF)) },
            onFilterClick = { navController.navigate(AppRoute.Filter) },
            onExtractAudioClick = {
                navController.navigate(AppRoute.Compression(CompressionType.EXTRACT_AUDIO))
            },
            onStripAudioClick = {
                navController.navigate(AppRoute.Compression(CompressionType.STRIP_AUDIO))
            },
            onTranscodeClick = {
                navController.navigate(AppRoute.Compression(CompressionType.TRANSCODE))
            },
            onSpeedClick = {
                navController.navigate(AppRoute.Compression(CompressionType.SPEED))
            },
            onReverseClick = {
                navController.navigate(AppRoute.Compression(CompressionType.REVERSE))
            },
            onConcatClick = {
                navController.navigate(AppRoute.Compression(CompressionType.CONCAT))
            },
            onCropClick = {
                navController.navigate(AppRoute.Compression(CompressionType.CROP))
            },
            onVolumeFadeClick = {
                navController.navigate(AppRoute.Compression(CompressionType.VOLUME_FADE))
            },
            onBack = { navController.popBackStack() }
        )
    }
}
