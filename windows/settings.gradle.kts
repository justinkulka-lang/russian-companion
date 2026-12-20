pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google()
    }
    versionCatalogs {
        create("libs") { from(files("../gradle/libs.versions.toml")) }
    }
}

// Keep the pilot independent of Android SDK discovery and release tasks.
rootProject.name = "russian-companion-windows"
include(":core", ":desktop")
