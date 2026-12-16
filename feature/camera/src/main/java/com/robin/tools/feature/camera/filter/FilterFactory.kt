package com.robin.tools.feature.camera.filter

import android.content.res.Resources
import com.robin.tools.feature.camera.R
import com.robin.tools.feature.camera.filter.effects.RawShaderFilter

object FilterFactory {
    fun create(type: FilterType, resources: Resources): GpuImageFilter {
        return when (type) {
            FilterType.NONE -> NoFilter(resources)
            FilterType.BEAUTY -> BeautyFilter(resources)
            FilterType.WARM -> RawShaderFilter(
                resources = resources,
                inlineFragmentShader = WARM_FRAGMENT_SHADER
            )
            FilterType.ANTIQUE -> RawShaderFilter(
                resources = resources,
                inlineFragmentShader = ANTIQUE_FRAGMENT_SHADER
            )
            FilterType.COOL -> RawShaderFilter(
                resources = resources,
                inlineFragmentShader = COOL_FRAGMENT_SHADER
            )
            FilterType.BRANNAN -> RawShaderFilter(
                resources = resources,
                fragmentShaderResId = R.raw.brannan,
                assetTextures = listOf(
                    "inputImageTexture2" to "filter/brannan_process.png",
                    "inputImageTexture3" to "filter/brannan_blowout.png",
                    "inputImageTexture4" to "filter/brannan_contrast.png",
                    "inputImageTexture5" to "filter/brannan_luma.png",
                    "inputImageTexture6" to "filter/brannan_screen.png"
                )
            )
            FilterType.FREUD -> RawShaderFilter(
                resources = resources,
                fragmentShaderResId = R.raw.freud,
                assetTextures = listOf(
                    "inputImageTexture2" to "filter/freud_rand.png"
                )
            )
            FilterType.HEFE -> RawShaderFilter(
                resources = resources,
                fragmentShaderResId = R.raw.hefe,
                assetTextures = listOf(
                    "inputImageTexture2" to "filter/edgeburn.png",
                    "inputImageTexture3" to "filter/hefemap.png",
                    "inputImageTexture4" to "filter/hefemap.png",
                    "inputImageTexture5" to "filter/hefesoftlight.png",
                    "inputImageTexture6" to "filter/hefemetal.png"
                )
            )
            FilterType.HUDSON -> RawShaderFilter(
                resources = resources,
                fragmentShaderResId = R.raw.hudson,
                assetTextures = listOf(
                    "inputImageTexture2" to "filter/hudsonbackground.png",
                    "inputImageTexture3" to "filter/overlaymap.png",
                    "inputImageTexture4" to "filter/hudsonmap.png"
                )
            )
            FilterType.INKWELL -> RawShaderFilter(
                resources = resources,
                fragmentShaderResId = R.raw.inkwell,
                assetTextures = listOf(
                    "inputImageTexture2" to "filter/inkwellmap.png"
                )
            )
            FilterType.N1977 -> RawShaderFilter(
                resources = resources,
                fragmentShaderResId = R.raw.n1977,
                assetTextures = listOf(
                    "inputImageTexture2" to "filter/n1977map.png"
                )
            )
            FilterType.NASHVILLE -> RawShaderFilter(
                resources = resources,
                fragmentShaderResId = R.raw.nashville,
                assetTextures = listOf(
                    "inputImageTexture2" to "filter/nashvillemap.png"
                )
            )
        }
    }

    // Pure math color grading shaders for presets whose legacy curve textures are not bundled.
    private val WARM_FRAGMENT_SHADER = """
        precision mediump float;
        varying vec2 textureCoordinate;
        uniform sampler2D inputImageTexture;
        void main() {
            vec4 c = texture2D(inputImageTexture, textureCoordinate);
            vec3 rgb = c.rgb;
            rgb.r = clamp(rgb.r * 1.12 + 0.04, 0.0, 1.0);
            rgb.g = clamp(rgb.g * 1.04 + 0.015, 0.0, 1.0);
            rgb.b = clamp(rgb.b * 0.88, 0.0, 1.0);
            rgb = clamp((rgb - 0.5) * 1.06 + 0.5, 0.0, 1.0);
            gl_FragColor = vec4(rgb, c.a);
        }
    """.trimIndent()

    private val ANTIQUE_FRAGMENT_SHADER = """
        precision mediump float;
        varying vec2 textureCoordinate;
        uniform sampler2D inputImageTexture;
        void main() {
            vec4 c = texture2D(inputImageTexture, textureCoordinate);
            float gray = dot(c.rgb, vec3(0.299, 0.587, 0.114));
            vec3 desat = mix(vec3(gray), c.rgb, 0.55);
            vec3 sepia = vec3(
                dot(desat, vec3(0.393, 0.769, 0.189)),
                dot(desat, vec3(0.349, 0.686, 0.168)),
                dot(desat, vec3(0.272, 0.534, 0.131))
            );
            vec3 rgb = mix(desat, sepia, 0.55);
            vec2 centered = textureCoordinate - vec2(0.5);
            float vignette = 1.0 - smoothstep(0.35, 0.85, length(centered)) * 0.25;
            gl_FragColor = vec4(clamp(rgb * vignette, 0.0, 1.0), c.a);
        }
    """.trimIndent()

    private val COOL_FRAGMENT_SHADER = """
        precision mediump float;
        varying vec2 textureCoordinate;
        uniform sampler2D inputImageTexture;
        void main() {
            vec4 c = texture2D(inputImageTexture, textureCoordinate);
            vec3 rgb = c.rgb;
            rgb.r = clamp(rgb.r * 0.88, 0.0, 1.0);
            rgb.g = clamp(rgb.g * 1.02 + 0.01, 0.0, 1.0);
            rgb.b = clamp(rgb.b * 1.14 + 0.04, 0.0, 1.0);
            rgb = clamp((rgb - 0.5) * 1.08 + 0.5, 0.0, 1.0);
            gl_FragColor = vec4(rgb, c.a);
        }
    """.trimIndent()
}
