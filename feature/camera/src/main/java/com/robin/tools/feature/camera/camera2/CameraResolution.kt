package com.robin.tools.feature.camera.camera2

/**
 * Resolution presets shared by Take Photo and Record Video.
 *
 * Dimensions are expressed in portrait orientation (width < height);
 * landscape preview streams match by [longEdge].
 */
enum class CameraResolution(
    val label: String,
    val portraitWidth: Int,
    val portraitHeight: Int,
    val bitRate: Int
) {
    HD_720P("720P", 720, 1280, 6_000_000),
    FHD_1080P("1080P", 1080, 1920, 12_000_000),
    UHD_4K("4K", 2160, 3840, 24_000_000);

    val longEdge: Int get() = portraitHeight

    val detailLabel: String get() = "$label (${portraitWidth}×${portraitHeight})"

    companion object {
        val DEFAULT: CameraResolution = FHD_1080P

        fun fromName(name: String?): CameraResolution =
            entries.firstOrNull { it.name == name } ?: DEFAULT

        fun resolveSupported(
            desired: CameraResolution,
            supported: List<CameraResolution>
        ): CameraResolution {
            if (supported.isEmpty()) return HD_720P
            if (desired in supported) return desired
            return supported.lastOrNull { it.longEdge <= desired.longEdge } ?: supported.first()
        }
    }
}
