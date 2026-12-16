package com.robin.tools.feature.camera.filter.effects

import android.content.res.Resources
import android.graphics.BitmapFactory
import android.opengl.GLES20
import android.opengl.GLUtils
import android.util.Log
import com.robin.tools.feature.camera.filter.GpuImageFilter
import com.robin.tools.feature.camera.filter.NoFilter

/**
 * GPU filter backed by a GLSL fragment shader (either from `res/raw` or inline)
 * with optional LUT/overlay textures loaded from `assets/` and common uniforms
 * (`strength`, `inputImageTextureWidth`, `inputImageTextureHeight`).
 */
class RawShaderFilter(
    resources: Resources,
    private val fragmentShaderResId: Int? = null,
    private val inlineFragmentShader: String? = null,
    private val assetTextures: List<Pair<String, String>> = emptyList(),
    private val strength: Float = 1.0f
) : GpuImageFilter(resources) {

    private var fragmentShaderSrc: String? = null
    private val extraTextures = mutableListOf<Pair<String, Int>>()

    override fun getVertexShader(): String = NoFilter.DEFAULT_VERTEX_SHADER

    override fun getFragmentShader(): String {
        return fragmentShaderSrc ?: loadFragmentShader().also { fragmentShaderSrc = it }
    }

    private fun loadFragmentShader(): String {
        inlineFragmentShader?.let { return it }
        val resId = fragmentShaderResId ?: return NoFilter.DEFAULT_FRAGMENT_SHADER
        return try {
            resources.openRawResource(resId).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load raw shader $resId", e)
            NoFilter.DEFAULT_FRAGMENT_SHADER
        }
    }

    override fun onInit() {
        releaseExtraTextures()
        for ((uniformName, assetPath) in assetTextures) {
            val texId = loadAssetTexture(assetPath)
            if (texId != 0) {
                extraTextures.add(uniformName to texId)
            }
        }
    }

    override fun onDraw() {
        extraTextures.forEachIndexed { index, (uniformName, texId) ->
            val unit = index + 1
            val location = uniformLocation(uniformName)
            if (location >= 0) {
                GLES20.glActiveTexture(GLES20.GL_TEXTURE0 + unit)
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
                GLES20.glUniform1i(location, unit)
            }
        }
        if (extraTextures.isNotEmpty()) {
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        }

        val strengthLoc = uniformLocation("strength")
        if (strengthLoc >= 0) {
            GLES20.glUniform1f(strengthLoc, strength)
        }
        val widthLoc = uniformLocation("inputImageTextureWidth")
        if (widthLoc >= 0) {
            GLES20.glUniform1f(widthLoc, inputWidth.coerceAtLeast(1).toFloat())
        }
        val heightLoc = uniformLocation("inputImageTextureHeight")
        if (heightLoc >= 0) {
            GLES20.glUniform1f(heightLoc, inputHeight.coerceAtLeast(1).toFloat())
        }
    }

    override fun destroy() {
        releaseExtraTextures()
        super.destroy()
    }

    private fun loadAssetTexture(assetPath: String): Int {
        val bitmap = try {
            resources.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode filter asset: $assetPath", e)
            null
        } ?: return 0

        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)
        val texId = textures[0]
        if (texId == 0) {
            bitmap.recycle()
            return 0
        }

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0)
        bitmap.recycle()
        return texId
    }

    private fun releaseExtraTextures() {
        if (extraTextures.isEmpty()) return
        val ids = extraTextures.map { it.second }.toIntArray()
        GLES20.glDeleteTextures(ids.size, ids, 0)
        extraTextures.clear()
    }

    companion object {
        private const val TAG = "RawShaderFilter"
    }
}
