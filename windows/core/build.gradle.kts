plugins {
    kotlin("jvm")
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

// Reuse one existing lesson. Never copy the entire Android asset tree.
tasks.processResources {
    from(rootProject.file("../app/src/main/assets/lessons")) {
        include("unit-07.md")
        into("pilot")
    }
}

dependencies {
    testImplementation(libs.junit)
}
