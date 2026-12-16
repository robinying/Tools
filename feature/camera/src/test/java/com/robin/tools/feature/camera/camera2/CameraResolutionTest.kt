package com.robin.tools.feature.camera.camera2

import org.junit.Assert.assertEquals
import org.junit.Test

class CameraResolutionTest {

    @Test
    fun fromName_returnsMatchingPresetOrDefault() {
        assertEquals(CameraResolution.HD_720P, CameraResolution.fromName("HD_720P"))
        assertEquals(CameraResolution.FHD_1080P, CameraResolution.fromName("FHD_1080P"))
        assertEquals(CameraResolution.UHD_4K, CameraResolution.fromName("UHD_4K"))
        assertEquals(CameraResolution.DEFAULT, CameraResolution.fromName(null))
        assertEquals(CameraResolution.DEFAULT, CameraResolution.fromName("UNKNOWN"))
    }

    @Test
    fun resolveSupported_picksExactOrFallsBackBelowDesired() {
        val all = listOf(CameraResolution.HD_720P, CameraResolution.FHD_1080P, CameraResolution.UHD_4K)
        assertEquals(CameraResolution.UHD_4K, CameraResolution.resolveSupported(CameraResolution.UHD_4K, all))

        val hdAndFhd = listOf(CameraResolution.HD_720P, CameraResolution.FHD_1080P)
        assertEquals(CameraResolution.FHD_1080P, CameraResolution.resolveSupported(CameraResolution.UHD_4K, hdAndFhd))

        val onlyHd = listOf(CameraResolution.HD_720P)
        assertEquals(CameraResolution.HD_720P, CameraResolution.resolveSupported(CameraResolution.FHD_1080P, onlyHd))

        assertEquals(CameraResolution.HD_720P, CameraResolution.resolveSupported(CameraResolution.FHD_1080P, emptyList()))
    }
}
