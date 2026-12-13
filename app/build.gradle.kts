plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "dev.russiancompanion"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "dev.russiancompanion"
        minSdk = 26
        targetSdk = 36
        versionCode = 5
        versionName = "2.0.0-dev"
        val gitCommit = providers.environmentVariable("GITHUB_SHA").orElse("local")
        buildConfigField("String", "GIT_COMMIT", "\"${gitCommit.get()}\"")
        buildConfigField("String", "VERSION_NAME", "\"2.0.0-dev\"")
        // Phone test builds from GitHub pass -PphoneVersionCode=<run number> so each new APK installs as an update.
        val phoneVersionCode = providers.gradleProperty("phoneVersionCode").orNull?.toIntOrNull()
        if (phoneVersionCode != null) versionCode = phoneVersionCode
        buildConfigField("int", "VERSION_CODE", (phoneVersionCode ?: 5).toString())
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    buildTypes {
        // Phone builds from GitHub can pass -PphoneOptimized=true for a faster APK: R8-optimized and not debuggable,
        // so ART compiles the bundled Compose baseline profiles. It still uses debug signing and still opens the
        // development units (BuildConfig.DEVELOPMENT_UNITS), so it is a personal phone build, never a public release.
        // Without the property (CI, tests, lint) the debug build is unchanged.
        debug {
            val phoneOptimized = providers.gradleProperty("phoneOptimized").orNull == "true"
            buildConfigField("boolean", "DEVELOPMENT_UNITS", phoneOptimized.toString())
            if (phoneOptimized) {
                isDebuggable = false
                isMinifyEnabled = true
                proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "src/main/proguard-rules.pro")
            }
        }
        release {
            buildConfigField("boolean", "DEVELOPMENT_UNITS", "false")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "src/main/proguard-rules.pro")
        }
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        disable += setOf("GradleDependency", "OldTargetApi", "AndroidGradlePluginVersion")
    }
}

// D7b (owner decision D18c): the phrase-audit allowlist is one file, audit/d7b-phrase-allowlist.txt. It is packaged
// as a Java resource of V2Validator's package (not an asset, string or screen), so the runtime validator reads the
// same bytes the blocking audit test reads. Learners never see it.
abstract class CopyPhraseAllowlist : DefaultTask() {
    @get:InputFile abstract val allowlist: RegularFileProperty
    @get:OutputDirectory abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        val target = outputDir.get().asFile.resolve("dev/russiancompanion/v2/curriculum")
        target.deleteRecursively()
        target.mkdirs()
        allowlist.get().asFile.copyTo(target.resolve("d7b-phrase-allowlist.txt"), overwrite = true)
    }
}

androidComponents {
    onVariants { variant ->
        val copy = tasks.register<CopyPhraseAllowlist>("copy${variant.name.replaceFirstChar { it.uppercase() }}PhraseAllowlist") {
            allowlist.set(rootProject.layout.projectDirectory.file("audit/d7b-phrase-allowlist.txt"))
        }
        variant.sources.resources?.addGeneratedSourceDirectory(copy, CopyPhraseAllowlist::outputDir)
    }
}

// Robolectric loads the full curriculum and retains Android sandboxes between
// classes. Give each worker room for those fixtures and bound sandbox retention.
tasks.withType<Test>().configureEach {
    maxHeapSize = "3g"
    maxParallelForks = 1
    forkEvery = 8L
    failFast = false
    val configuredTemp = providers.gradleProperty("hostTestTempRoot")
        .orElse(providers.environmentVariable("RC_TEST_TEMP")).orNull
    val shortTemp = configuredTemp?.let { rootProject.file(it) }
        ?: if (System.getProperty("os.name").startsWith("Windows"))
            File(System.getProperty("java.io.tmpdir")).toPath().root.resolve("rc-test-tmp").toFile()
        else null
    if (shortTemp != null) systemProperty("java.io.tmpdir", shortTemp.absolutePath)
    doFirst {
        if (shortTemp != null) {
            check(shortTemp.isDirectory || shortTemp.mkdirs()) {
                "Cannot create short host test temp root $shortTemp; set -PhostTestTempRoot to a writable short path"
            }
            logger.lifecycle("Host test temp root: ${shortTemp.absolutePath}")
        }
        logger.lifecycle("Host test resources: heap=$maxHeapSize, forks=$maxParallelForks, recycle after $forkEvery classes")
    }
}

tasks.register<JavaExec>("checkReleaseGate") {
    group = "verification"
    description = "Refuses a public release until the packaged catalog and retained-evidence manifest clear the release gate."
    val compileKotlin = tasks.named("compileDebugKotlin")
    dependsOn(compileKotlin)
    workingDir = rootProject.layout.projectDirectory.asFile
    mainClass.set("dev.russiancompanion.release.ReleaseGateKt")
    classpath(compileKotlin.map { it.outputs.files }, configurations.named("debugRuntimeClasspath"))
    isIgnoreExitValue = true
    doLast {
        val exitValue = executionResult.get().exitValue
        val report = rootProject.file("app/build/reports/release-gate.txt")
        if (!report.isFile) {
            throw GradleException("The release gate did not write a report.")
        }
        val text = report.readText().trim()
        if (exitValue != 0 || !text.startsWith("APPROVED")) {
            throw GradleException("Public release is not approved.\n$text")
        }
    }
}

// Explicit authoring checks, separate from startup validation and release acceptance.
// A fresh output path prevents accidental replacement of retained verification evidence.
for ((taskName, strict) in listOf("reportCurriculumDesign" to false, "checkCurriculumDesign" to true)) {
    tasks.register<JavaExec>(taskName) {
        group = "verification"
        description = if (strict) "Reports curriculum design signals and fails while any remain unresolved."
            else "Writes assessment/teaching diagnostics without claiming curriculum acceptance."
        val compileKotlin = tasks.named("compileDebugKotlin")
        dependsOn(compileKotlin)
        workingDir = rootProject.layout.projectDirectory.asFile
        mainClass.set("dev.russiancompanion.v2.curriculum.CurriculumDesignCliKt")
        classpath(compileKotlin.map { it.outputs.files }, configurations.named("debugRuntimeClasspath"), androidComponents.sdkComponents.bootClasspath)
        doFirst {
            val reportPath = providers.gradleProperty("curriculumDesignOutput").orNull
                ?: throw GradleException("Provide -PcurriculumDesignOutput=/absolute/fresh-report.json")
            args("--input", rootProject.file("app/src/main/assets/content/v2-curriculum.json").absolutePath,
                "--output", reportPath)
            if (strict) args("--check")
        }
    }
}

tasks.register<JavaExec>("generateListenCheckSheet") {
    group = "verification"
    description = "Writes the offline A2-18 listen-check sheet for one block (-PlistenCheckBlock=1)."
    val compileKotlin = tasks.named("compileDebugKotlin")
    dependsOn(compileKotlin)
    workingDir = rootProject.layout.projectDirectory.asFile
    mainClass.set("dev.russiancompanion.v2.audio.ListenCheckCliKt")
    classpath(compileKotlin.map { it.outputs.files }, configurations.named("debugRuntimeClasspath"), androidComponents.sdkComponents.bootClasspath)
    doFirst {
        val block = providers.gradleProperty("listenCheckBlock").orNull ?: throw GradleException("Provide -PlistenCheckBlock=1")
        args("--repo", rootProject.projectDir.absolutePath, "--block", block,
            "--output", rootProject.file("audit/listen-check/block$block.html").absolutePath)
    }
}

fun isReleaseOutputTask(name: String): Boolean {
    if (name.isEmpty()) return false
    if (name.contains("Test") || name.contains("Lint") || name.startsWith("lint")) return false
    if (name.contains("checkReleaseGate")) return false
    if (!name.contains("Release")) return false
    return when {
        name.startsWith("assemble") -> true
        name.startsWith("bundle") -> !name.contains("Classes") && !name.contains("Lib")
        name.startsWith("publish") -> true
        name.startsWith("install") -> true
        name.startsWith("sign") -> true
        name.startsWith("package") -> {
            name == "packageRelease" ||
                name.endsWith("Release") ||
                name.endsWith("ReleaseBundle") ||
                name.endsWith("ReleaseApk") ||
                name.endsWith("ReleaseAab") ||
                name.endsWith("ReleaseUniversalApk")
        }
        else -> false
    }
}

tasks.configureEach {
    if (isReleaseOutputTask(name)) {
        dependsOn("checkReleaseGate")
    }
}

tasks.register("verifyReleaseGateAttachment") {
    group = "verification"
    description = "Proves every realized release APK/AAB/publish task depends on checkReleaseGate."
    doLast {
        val required = listOf(
            "assembleRelease",
            "packageRelease",
            "bundleRelease",
            "packageReleaseBundle",
        )
        for (taskName in required) {
            val task = tasks.findByName(taskName) ?: tasks.named(taskName).get()
            val deps = task.taskDependencies.getDependencies(task).map { it.name }
            if ("checkReleaseGate" !in deps) {
                throw GradleException("$taskName is not fail-closed through checkReleaseGate. deps=$deps")
            }
        }
        val ungated = tasks.filter { isReleaseOutputTask(it.name) }.filter { task ->
            "checkReleaseGate" !in task.taskDependencies.getDependencies(task).map { it.name }
        }
        if (ungated.isNotEmpty()) {
            throw GradleException(
                "Release output tasks are not gated: ${ungated.joinToString { it.name }}",
            )
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)
    implementation(libs.room.runtime)
    implementation(libs.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    ksp(libs.room.compiler)
    testImplementation(composeBom)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.81.0")
    debugImplementation(libs.compose.ui.test.manifest)
}
