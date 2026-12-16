plugins {
    alias(libs.plugins.tools.android.feature)
}

android {
    namespace = "com.robin.tools.feature.ebook"
}

dependencies {
    implementation(libs.epublib.core) {
        exclude(group = "xmlpull")
        exclude(group = "net.sf.kxml", module = "kxml2")
    }
    implementation(libs.pdfbox.android)
    implementation(libs.slf4j.nop)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
