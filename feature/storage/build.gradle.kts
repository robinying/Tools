plugins {
    alias(libs.plugins.tools.android.feature)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.robin.tools.feature.storage"

    testOptions {
        unitTests {
            // ViewModel 的失败路径会调用 android.util.Log，JVM 测试中需要返回默认值而不是抛异常。
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    api(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
