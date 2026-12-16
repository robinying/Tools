plugins {
    alias(libs.plugins.tools.android.feature)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.robin.tools.feature.media"
}

dependencies {
    implementation(libs.smartexception)
    implementation(libs.coil.compose)
    implementation(libs.kotlinx.serialization.json)

    // FFmpegKit (bundle from local aar)
    implementation(files("libs/ffmpeg-kit.aar"))

    // OpenCV Android SDK v4.12.0 (Java API, no NDK/JNI required)
    implementation(files("libs/opencv.aar"))

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
