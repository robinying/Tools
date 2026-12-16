package com.robin.tools.feature.camera.ui.record

import com.robin.tools.feature.camera.camera2.CameraResolution
import com.robin.tools.feature.camera.filter.FilterType

data class RecordUiState(
    val isRecording: Boolean = false,
    val isCountingDown: Boolean = false,
    val countdownValue: Int = 3,
    val currentFilter: FilterType = FilterType.NONE,
    val resolution: CameraResolution = CameraResolution.DEFAULT,
    val supportedResolutions: List<CameraResolution> = listOf(CameraResolution.HD_720P),
    val segmentCount: Int = 0,
    val totalRecordedMs: Long = 0,
    val isFrontCamera: Boolean = false,
    val isCameraReady: Boolean = false,
    /** True while closing one camera and opening the other — blocks double-tap. */
    val isSwitchingCamera: Boolean = false,
    val isProcessing: Boolean = false,
    val outputVideoPath: String? = null,
    val error: String? = null
)
