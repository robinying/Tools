plugins {
    alias(libs.plugins.tools.android.feature)
}

android {
    namespace = "com.robin.tools.feature.face"

    aaptOptions {
        noCompress("tflite")
    }
}

dependencies {
    // ML Kit Face Detection (bundled, arm64-v8a only via app-level ndk abiFilters)
    implementation("com.google.mlkit:face-detection:16.1.7")
    implementation(libs.mlkit.segmentation.selfie)

    // TensorFlow Lite (MobileFaceNet inference)
    implementation("org.tensorflow:tensorflow-lite:2.14.0")

    // EXIF orientation handling
    implementation(libs.androidx.exifinterface)
    implementation(libs.coil.compose)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
