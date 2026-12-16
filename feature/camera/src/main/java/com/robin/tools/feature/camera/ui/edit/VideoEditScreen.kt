package com.robin.tools.feature.camera.ui.edit

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.SurfaceTexture
import android.view.Surface
import android.view.TextureView
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.robin.tools.core.ui.TextOptionChip
import com.robin.tools.core.ui.ToolsTopAppBar
import com.robin.tools.feature.camera.R
import com.robin.tools.feature.camera.editor.SubtitleCue
import com.robin.tools.feature.camera.editor.SubtitleStyle
import com.robin.tools.feature.camera.filter.FilterType
import com.robin.tools.feature.camera.filter.stringRes
import com.robin.tools.feature.camera.storage.CameraFileManager
import java.io.File
import com.robin.tools.core.ui.AppIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEditScreen(
    videoPath: String,
    onBack: () -> Unit,
    onComplete: (String) -> Unit = {},
    viewModel: VideoEditViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val fileManager = remember { CameraFileManager(context) }
    var showWatermarkDialog by remember { mutableStateOf(false) }
    var watermarkInput by remember { mutableStateOf("") }
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var subtitleInput by remember { mutableStateOf("") }
    var subtitleStartSec by remember { mutableFloatStateOf(0f) }
    var subtitleEndSec by remember { mutableFloatStateOf(3f) }

    val stickerPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bmp = BitmapFactory.decodeStream(stream)
                if (bmp != null) {
                    val maxEdge = 512
                    val scale = maxOf(bmp.width, bmp.height).toFloat() / maxEdge
                    val sticker = if (scale > 1f) {
                        Bitmap.createScaledBitmap(
                            bmp,
                            (bmp.width / scale).toInt().coerceAtLeast(1),
                            (bmp.height / scale).toInt().coerceAtLeast(1),
                            true
                        ).also { if (it !== bmp) bmp.recycle() }
                    } else {
                        bmp
                    }
                    viewModel.addSticker(sticker)
                    Toast.makeText(context, R.string.edit_sticker_added, Toast.LENGTH_SHORT).show()
                }
            }
        } catch (_: Exception) {
        }
    }

    val srtPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        try {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                viewModel.importSrt(reader.readText())
                Toast.makeText(context, R.string.edit_srt_imported, Toast.LENGTH_SHORT).show()
            }
        } catch (_: Exception) {
            Toast.makeText(context, R.string.edit_srt_failed, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(videoPath) { viewModel.loadVideo(context, videoPath) }

    // Watermark input dialog
    if (showWatermarkDialog) {
        AlertDialog(
            onDismissRequest = { showWatermarkDialog = false },
            title = { Text(stringResource(R.string.edit_watermark_title)) },
            text = {
                OutlinedTextField(
                    value = watermarkInput,
                    onValueChange = { watermarkInput = it },
                    label = { Text(stringResource(R.string.edit_watermark_hint)) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (watermarkInput.isNotBlank()) {
                        viewModel.setWatermark(watermarkInput)
                        watermarkInput = ""
                    }
                    showWatermarkDialog = false
                }) { Text(stringResource(R.string.edit_add)) }
            },
            dismissButton = {
                TextButton(onClick = { showWatermarkDialog = false }) { Text(stringResource(R.string.edit_cancel)) }
            }
        )
    }

    if (showSubtitleDialog) {
        val durSec = (uiState.durationMs / 1000f).coerceAtLeast(1f)
        AlertDialog(
            onDismissRequest = { showSubtitleDialog = false },
            title = { Text(stringResource(R.string.edit_subtitle_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subtitleInput,
                        onValueChange = { subtitleInput = it.take(120) },
                        label = { Text(stringResource(R.string.edit_subtitle_hint)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(stringResource(R.string.edit_subtitle_start, subtitleStartSec.toInt()))
                    Slider(
                        value = subtitleStartSec,
                        onValueChange = {
                            subtitleStartSec = it
                            if (subtitleEndSec <= subtitleStartSec) {
                                subtitleEndSec = (subtitleStartSec + 1f).coerceAtMost(durSec)
                            }
                        },
                        valueRange = 0f..durSec
                    )
                    Text(stringResource(R.string.edit_subtitle_end, subtitleEndSec.toInt()))
                    Slider(
                        value = subtitleEndSec,
                        onValueChange = { subtitleEndSec = it.coerceAtLeast(subtitleStartSec + 0.5f) },
                        valueRange = 0f..durSec
                    )
                    TextButton(onClick = { srtPicker.launch("*/*") }) {
                        Text(stringResource(R.string.edit_import_srt))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (subtitleInput.isNotBlank()) {
                        viewModel.addSubtitle(
                            SubtitleCue(
                                startMs = (subtitleStartSec * 1000).toLong(),
                                endMs = (subtitleEndSec * 1000).toLong(),
                                text = subtitleInput.trim()
                            )
                        )
                        subtitleInput = ""
                    }
                    showSubtitleDialog = false
                }) { Text(stringResource(R.string.edit_add)) }
            },
            dismissButton = {
                TextButton(onClick = { showSubtitleDialog = false }) {
                    Text(stringResource(R.string.edit_cancel))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            ToolsTopAppBar(
                title = stringResource(R.string.edit_title),
                onBack = onBack,
                backContentDescription = stringResource(R.string.record_back),
                actions = {
                    TextButton(
                        onClick = {
                            val out = File(fileManager.outputDir, "edited_${System.currentTimeMillis()}.mp4")
                            viewModel.export(out, onComplete)
                        },
                        enabled = !uiState.isExporting && uiState.durationMs > 0
                    ) {
                        if (uiState.isExporting) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text(stringResource(R.string.edit_export), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.durationMs == 0L) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Video preview
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            TextureView(ctx).apply {
                                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                    override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                                        viewModel.setupPlayer(context, Surface(st))
                                    }
                                    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {}
                                    override fun onSurfaceTextureDestroyed(st: SurfaceTexture) = true
                                    override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Watermark overlay
                    if (uiState.watermarkText.isNotEmpty()) {
                        Text(
                            uiState.watermarkText,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    // Sticker previews (top-start stack)
                    uiState.stickers.forEachIndexed { index, sticker ->
                        if (!sticker.isRecycled) {
                            Image(
                                bitmap = sticker.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = (12 + index * 24).dp, top = 12.dp)
                                    .size(72.dp)
                            )
                        }
                    }

                    // Play/Pause
                    IconButton(
                        onClick = { viewModel.togglePlayback() },
                        modifier = Modifier.align(Alignment.Center).size(56.dp)
                    ) {
                        Icon(
                            if (uiState.isPlaying) AppIcons.Pause else Icons.Default.PlayArrow,
                            "Play", tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(48.dp)
                        )
                    }
                }

                // Filter selector
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(FilterType.entries) { filter ->
                        TextOptionChip(
                            selected = filter == uiState.currentFilter,
                            onClick = { viewModel.setFilter(filter) },
                            label = stringResource(filter.stringRes())
                        )
                    }
                }

                // Toolbar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = { showWatermarkDialog = true }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(AppIcons.TextFields, "Watermark")
                            Text(stringResource(R.string.edit_watermark), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    IconButton(onClick = { stickerPicker.launch("image/*") }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(AppIcons.EmojiEmotions, stringResource(R.string.edit_sticker))
                            Text(stringResource(R.string.edit_sticker), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    IconButton(onClick = {
                        subtitleStartSec = (uiState.currentPositionMs / 1000f).coerceAtLeast(0f)
                        subtitleEndSec = (subtitleStartSec + 3f)
                            .coerceAtMost((uiState.durationMs / 1000f).coerceAtLeast(1f))
                        showSubtitleDialog = true
                    }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(AppIcons.ClosedCaption, stringResource(R.string.edit_subtitle))
                            Text(
                                stringResource(R.string.edit_subtitle),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                if (uiState.subtitles.isNotEmpty()) {
                    Text(
                        stringResource(R.string.edit_subtitle_count, uiState.subtitles.size),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubtitleStyle.entries.forEach { style ->
                            com.robin.tools.core.ui.TextOptionChip(
                                selected = uiState.subtitleStyle == style,
                                onClick = { viewModel.setSubtitleStyle(style) },
                                label = stringResource(
                                    when (style) {
                                        SubtitleStyle.CLASSIC -> R.string.edit_subtitle_style_classic
                                        SubtitleStyle.YELLOW -> R.string.edit_subtitle_style_yellow
                                        SubtitleStyle.MINIMAL -> R.string.edit_subtitle_style_minimal
                                        SubtitleStyle.TOP -> R.string.edit_subtitle_style_top
                                    }
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }

        uiState.error?.let {
            Snackbar(modifier = Modifier.padding(16.dp)) { Text(it) }
        }
    }
}
