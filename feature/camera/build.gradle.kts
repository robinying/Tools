plugins {
    alias(libs.plugins.tools.android.feature)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.robin.tools.feature.camera"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
