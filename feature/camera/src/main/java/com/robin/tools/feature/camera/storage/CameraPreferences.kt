package com.robin.tools.feature.camera.storage

import android.content.Context
import com.robin.tools.feature.camera.camera2.CameraResolution

/** Persists user-selected photo and video camera resolutions. */
class CameraPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun getPhotoResolution(): CameraResolution =
        CameraResolution.fromName(prefs.getString(KEY_PHOTO_RESOLUTION, null))

    fun setPhotoResolution(resolution: CameraResolution) {
        prefs.edit().putString(KEY_PHOTO_RESOLUTION, resolution.name).apply()
    }

    fun getVideoResolution(): CameraResolution =
        CameraResolution.fromName(prefs.getString(KEY_VIDEO_RESOLUTION, null))

    fun setVideoResolution(resolution: CameraResolution) {
        prefs.edit().putString(KEY_VIDEO_RESOLUTION, resolution.name).apply()
    }

    companion object {
        private const val PREFS_NAME = "camera_preferences"
        private const val KEY_PHOTO_RESOLUTION = "photo_resolution"
        private const val KEY_VIDEO_RESOLUTION = "video_resolution"
    }
}
