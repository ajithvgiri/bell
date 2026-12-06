plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":composeApp"))
    implementation(compose.desktop.currentOs)
}

compose.desktop {
    application {
        mainClass = "com.ajithvgiri.bell.desktop.MainKt"
        nativeDistributions {
            packageName = "Bell"
            packageVersion = "5.0.0"
        }
    }
}
