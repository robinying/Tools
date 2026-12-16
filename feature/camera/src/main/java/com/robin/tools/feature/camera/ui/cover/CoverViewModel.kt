package com.robin.tools.feature.camera.ui.cover

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.robin.tools.feature.camera.storage.CameraFileManager
import com.robin.tools.feature.camera.storage.GallerySaver
import com.robin.tools.feature.camera.storage.VideoPathResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

data class CoverUiState(
    val durationMs: Long = 0,
    val thumbnails: List<Pair<Long, Bitmap>> = emptyList(),
    val selectedTimeMs: Long = 0,
    val selectedBitmap: Bitmap? = null,
    val saved: Boolean = false,
    val error: String? = null
)

class CoverViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CoverUiState())
    val uiState: StateFlow<CoverUiState> = _uiState.asStateFlow()
    private var videoPath: String = ""

    fun loadVideo(context: Context, path: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                videoPath = VideoPathResolver.resolve(context, path)
                retriever.setDataSource(videoPath)
                val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L

                val interval = (dur / 12).coerceAtLeast(500)
                val frames = mutableListOf<Pair<Long, Bitmap>>()
                var t = 0L
                while (t < dur) {
                    val frame = retriever.getFrameAtTime(t * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    if (frame != null) {
                        frames.add(t to Bitmap.createScaledBitmap(frame, 160, 90, false))
                        if (frame !== frames.last().second) frame.recycle()
                    }
                    t += interval
                }
                val oldThumbs = _uiState.value.thumbnails
                val oldSelected = _uiState.value.selectedBitmap
                _uiState.update {
                    it.copy(
                        durationMs = dur,
                        thumbnails = frames,
                        selectedBitmap = null,
                        error = null
                    )
                }
                recycleThumbnailPairs(oldThumbs)
                recycleQuietly(oldSelected)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to load: ${e.message}") }
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun selectFrame(timeMs: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(videoPath)
                val fullFrame = retriever.getFrameAtTime(timeMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                val previous = _uiState.value.selectedBitmap
                _uiState.update { it.copy(selectedTimeMs = timeMs, selectedBitmap = fullFrame) }
                if (previous != null && previous !== fullFrame) {
                    recycleQuietly(previous)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to get frame: ${e.message}") }
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun saveCover(context: Context, onSaved: (String) -> Unit) {
        val bmp = _uiState.value.selectedBitmap ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val outputDir = CameraFileManager(context).outputDir
                val file = File(outputDir, "cover_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                val fileWritten = file.exists() && file.length() > 0
                if (!fileWritten) {
                    _uiState.update { it.copy(saved = false, error = "Save failed") }
                    return@launch
                }
                val galleryUri = GallerySaver.saveImage(context, file)
                val savedLocation = if (galleryUri != null) {
                    file.delete()
                    galleryUri.toString()
                } else {
                    file.absolutePath
                }
                _uiState.update { it.copy(saved = true, error = null) }
                launch(Dispatchers.Main) { onSaved(savedLocation) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Save failed: ${e.message}") }
            }
        }
    }

    override fun onCleared() {
        recycleThumbnailPairs(_uiState.value.thumbnails)
        recycleQuietly(_uiState.value.selectedBitmap)
        super.onCleared()
    }

    private fun recycleThumbnailPairs(pairs: List<Pair<Long, Bitmap>>) {
        pairs.forEach { (_, bmp) -> recycleQuietly(bmp) }
    }

    private fun recycleQuietly(bitmap: Bitmap?) {
        if (bitmap != null && !bitmap.isRecycled) {
            bitmap.recycle()
        }
    }
}
