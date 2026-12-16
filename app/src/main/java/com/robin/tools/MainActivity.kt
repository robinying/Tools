package com.robin.tools

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.robin.tools.core.widget.SwipeBackContainer
import com.robin.tools.feature.media.data.CompressionManager
import com.robin.tools.feature.media.data.CompressionTaskState
import com.robin.tools.history.TaskHistoryDatabase
import com.robin.tools.history.TaskHistoryRecorder
import com.robin.tools.history.TaskHistoryRepository
import com.robin.tools.history.TaskHistoryViewModel
import com.robin.tools.navigation.AppRoute
import com.robin.tools.navigation.SharedPayload
import com.robin.tools.navigation.cameraNavGraph
import com.robin.tools.navigation.mediaNavGraph
import com.robin.tools.navigation.toSharedPayload
import com.robin.tools.navigation.toolkitNavGraph
import com.robin.tools.navigation.utilityNavGraph
import com.robin.tools.tool.ToolCategory
import com.robin.tools.tool.ToolEntry
import com.robin.tools.tool.ToolGroup
import com.robin.tools.tool.ToolPreferences
import com.robin.tools.ui.screens.HomeScreen
import com.robin.tools.ui.screens.ToolCategoryScreen
import com.robin.tools.ui.theme.ThemeConfig
import com.robin.tools.ui.theme.ThemeMode
import com.robin.tools.ui.theme.ThemePreferences
import com.robin.tools.ui.theme.ToolsTheme
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private val sharedContent = MutableStateFlow<SharedPayload?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // A share intent survives configuration changes; only consume it on first creation.
        if (savedInstanceState == null) {
            sharedContent.value = intent.toSharedPayload(this)
        }

        setContent {
            val themePreferences = remember { ThemePreferences(this) }
            val themeConfig by themePreferences.config.collectAsState()
            ToolsTheme(themeConfig = themeConfig) {
                MainNavHost(
                    sharedContent = sharedContent,
                    themeConfig = themeConfig,
                    onThemeModeChange = themePreferences::setThemeMode,
                    onDynamicColorChange = themePreferences::setDynamicColor
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        sharedContent.value = intent.toSharedPayload(this)
    }
}

@Composable
private fun MainNavHost(
    sharedContent: MutableStateFlow<SharedPayload?>,
    themeConfig: ThemeConfig,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val toolPreferences = remember { ToolPreferences(context) }
    val favorites by toolPreferences.favorites.collectAsState()
    val recents by toolPreferences.recents.collectAsState()

    val historyRepository = remember {
        TaskHistoryRepository(TaskHistoryDatabase.getInstance(context).historyDao())
    }
    val recorderScope = rememberCoroutineScope()
    val recorder = remember { TaskHistoryRecorder(historyRepository, recorderScope) }
    val historyViewModel: TaskHistoryViewModel = viewModel(
        factory = TaskHistoryViewModel.Factory(historyRepository)
    )

    // Media work is executed by a foreground service; record only the transition
    // into Finished so activity recreation does not duplicate entries.
    LaunchedEffect(Unit) {
        var previous: CompressionTaskState? = null
        CompressionManager.taskState.collect { state ->
            if (state is CompressionTaskState.Finished &&
                previous is CompressionTaskState.Processing
            ) {
                val type = CompressionManager.activeType
                recorder.record(
                    toolId = type?.let { "media_${it.name}" } ?: "media_task",
                    title = context.getString(R.string.tool_media_title),
                    detail = buildString {
                        type?.let { append(it.name.replace('_', ' ')) }
                        if (isNotEmpty()) append(" · ")
                        append(state.message)
                    },
                    outputUri = state.outputUri,
                    isSuccess = state.isSuccess
                )
            }
            previous = state
        }
    }

    val payload by sharedContent.collectAsState()
    LaunchedEffect(payload) {
        payload?.let {
            navController.navigate(AppRoute.ShareEntry(it.uri, it.mimeType, it.text))
            sharedContent.value = null
        }
    }

    var pendingCameraVideoAction by remember { mutableStateOf<String?>(null) }
    val cameraVideoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val action = pendingCameraVideoAction
        pendingCameraVideoAction = null
        uri?.let {
            when (action) {
                "camera_edit" -> navController.navigate(AppRoute.VideoEdit(it.toString()))
                "camera_trim" -> navController.navigate(AppRoute.VideoTrim(it.toString()))
                "camera_cover" -> navController.navigate(AppRoute.CoverSelect(it.toString()))
            }
        }
    }

    val openTool: (ToolEntry) -> Unit = { tool ->
        toolPreferences.recordRecent(tool.id)
        when (tool.id) {
            "camera_edit", "camera_trim", "camera_cover" -> {
                pendingCameraVideoAction = tool.id
                cameraVideoPickerLauncher.launch("video/*")
            }
            else -> navController.navigate(tool.route)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        NavHost(
            navController = navController,
            startDestination = AppRoute.Home
        ) {
            composable<AppRoute.Home> {
                HomeScreen(
                    favorites = favorites,
                    recents = recents,
                    historyViewModel = historyViewModel,
                    themeConfig = themeConfig,
                    onThemeModeChange = onThemeModeChange,
                    onDynamicColorChange = onDynamicColorChange,
                    onCategoryClick = { category ->
                        navController.navigate(AppRoute.ToolCategoryRoute(category.name))
                    },
                    onToolClick = openTool,
                    onToggleFavorite = { toolPreferences.toggleFavorite(it.id) }
                )
            }

            composable<AppRoute.ToolCategoryRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<AppRoute.ToolCategoryRoute>()
                val category = ToolCategory.entries
                    .firstOrNull { it.name == route.category }
                    ?: ToolCategory.CREATE
                val group = route.group?.let { name ->
                    ToolGroup.entries.firstOrNull { it.name == name }
                }
                SwipeBackContainer(onBack = { navController.popBackStack() }) {
                    ToolCategoryScreen(
                        category = category,
                        group = group,
                        favorites = favorites,
                        onGroupClick = { toolGroup ->
                            navController.navigate(
                                AppRoute.ToolCategoryRoute(category.name, toolGroup.name)
                            )
                        },
                        onToolClick = openTool,
                        onToggleFavorite = { toolPreferences.toggleFavorite(it.id) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            cameraNavGraph(navController, recorder)
            mediaNavGraph(navController)
            toolkitNavGraph(navController, recorder)
            utilityNavGraph(navController, recorder, historyViewModel)
        }
    }
}
