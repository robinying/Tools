plugins {
    alias(libs.plugins.tools.android.feature)
}

android {
    namespace = "com.robin.tools.feature.toolkit"

    testOptions {
        unitTests {
            // ViewModels log through android.util.Log on JVM tests.
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    implementation(libs.coil.compose)
    implementation(libs.androidx.exifinterface)
    implementation(libs.zxing.core)

    // ML Kit: bundled models so the tools work offline.
    implementation(libs.mlkit.barcode)
    implementation(libs.mlkit.text.chinese)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    testImplementation(libs.kotlinx.coroutines.test)
}
