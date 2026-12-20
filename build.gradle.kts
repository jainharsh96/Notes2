//// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath(libs.compose.gradle.plugin)
    }
}
plugins {
    alias(libs.plugins.multiplatform) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.androidKmpLibrary) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.composeCompiler) apply false
}

// run -> ./gradlew assembleRelease -Pmyapp.enableComposeCompilerReports=true --rerun-tasks
subprojects {
    tasks.withType(org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask::class.java).configureEach {
        compilerOptions {
            if (project.findProperty("myapp.enableComposeCompilerReports") == "true") {
                freeCompilerArgs.addAll(
                    listOf(
                        "-P",
                        "plugin:androidx.compose.compiler.plugins.kotlin:reportsDestination=" +
                                project.buildDir.absolutePath + "/compose_metrics",
                    )
                )
                freeCompilerArgs.addAll(
                    listOf(
                        "-P",
                        "plugin:androidx.compose.compiler.plugins.kotlin:metricsDestination=" +
                                project.buildDir.absolutePath + "/compose_metrics",
                    )
                )
            }
        }
    }
}


// Fails every release build (Android, iOS, desktop) while @RemoveBeforeRelease is left in shipping code.
// Debug builds never depend on this task. Test and debug-only source sets are not scanned.
val checkRemoveBeforeRelease = tasks.register("checkRemoveBeforeRelease") {
    group = "verification"
    description = "Fails if @RemoveBeforeRelease is used in release source code."
    val sources = files(subprojects.map { sub ->
        sub.fileTree("src") {
            include("**/*.kt", "**/*.java")
            exclude("*Test/**", "test/**", "*Debug/**", "debug/**", "**/RemoveBeforeRelease.kt")
        }
    })
    val root = rootDir
    val marker = layout.buildDirectory.file("checkRemoveBeforeRelease/passed")
    inputs.files(sources).withPropertyName("sources").withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.file(marker)
    doLast {
        val annotation = Regex("""@(?:\w+:)?(?:[\w.]+\.)?RemoveBeforeRelease\b""")
        val usages = sources.files.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                val code = line.trim()
                val isComment = code.startsWith("//") || code.startsWith("*")
                if (!isComment && annotation.containsMatchIn(code)) "${file.relativeTo(root)}:${index + 1}: $code" else null
            }
        }
        if (usages.isNotEmpty()) {
            throw GradleException(
                "Release build blocked: remove temporary testing code marked @RemoveBeforeRelease:\n" +
                        usages.joinToString("\n") { "  $it" }
            )
        }
        marker.get().asFile.apply { parentFile.mkdirs(); writeText("ok") }
    }
}

subprojects {
    tasks.configureEach {
        if (name.contains("Release")) dependsOn(checkRemoveBeforeRelease)
    }
}

// DebugOnly: calls to @DebugOnly functions compile only when the compilation opts in, i.e. in debug builds.
// Android compiles per variant; iOS/desktop compile once, so for those use the requested tasks / Xcode configuration.
val isReleaseBuild = gradle.startParameter.taskNames.any { it.contains("Release") } ||
        providers.environmentVariable("CONFIGURATION").orNull?.contains("Release") == true
subprojects {
    tasks.withType(org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask::class.java).configureEach {
        val allowDebugOnlyCalls = when {
            name.contains("Release") -> false
            name.contains("Debug") -> true
            else -> !isReleaseBuild
        }
        if (allowDebugOnlyCalls) compilerOptions.optIn.add("com.notes.shared.utils.DebugOnly")
    }
}
