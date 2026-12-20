plugins {
    kotlin("jvm") version libs.versions.kotlin.get() apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("org.jetbrains.compose") version "1.10.3" apply false
}
