plugins {
    kotlin("jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

dependencies {
    implementation(project(":core"))
    implementation(compose.desktop.currentOs)
}

compose.desktop {
    application {
        mainClass = "dev.russiancompanion.desktop.MainKt"
        nativeDistributions {
            packageName = "RussianCompanionPilot"
            // Keep the pilot identity separate from all Android versions.
            packageVersion = "0.1.0"
            includeAllModules = true
        }
    }
}
