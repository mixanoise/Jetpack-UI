plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "io.github.mixanoise.jetpackui.lab"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.github.mixanoise.jetpackui.lab"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    // Compile the real examples from the skill. No copied theme or component implementation.
    sourceSets.getByName("main").java.srcDir(layout.buildDirectory.dir("generated/jetpackUi"))
}

val syncJetpackUi by tasks.registering(Sync::class) {
    from(rootProject.file("../jetpack-ui/examples")) {
        include("AppTheme.kt", "AppComponents.kt", "AppFeedback.kt", "AppMotionExamples.kt", "AppEngineeringExamples.kt")
    }
    into(layout.buildDirectory.dir("generated/jetpackUi"))
}
tasks.named("preBuild") { dependsOn(syncJetpackUi) }
tasks.matching { it.name.startsWith("compile") && it.name.endsWith("Kotlin") }.configureEach {
    dependsOn(syncJetpackUi)
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.runtime:runtime")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    // Full ui-tooling 1.7.6 brings Material transitively; keep preview annotations only.
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("junit:junit:4.13.2")
}

// Resolve actual compile/runtime artifacts, including transitive dependencies.
// BOM constraints alone are not material libraries.
tasks.register("verifyMaterialFree") {
    group = "verification"
    doLast {
        val configurationsToCheck = configurations.filter {
            it.isCanBeResolved && (it.name.endsWith("CompileClasspath") || it.name.endsWith("RuntimeClasspath"))
        }
        check(configurationsToCheck.isNotEmpty()) { "No classpaths were resolved" }
        val failures = mutableListOf<String>()
        configurationsToCheck.forEach { configuration ->
            configuration.incoming.resolutionResult.allDependencies.filterIsInstance<org.gradle.api.artifacts.result.UnresolvedDependencyResult>().forEach { dependency ->
                failures.add("${configuration.name}: unresolved ${dependency.requested}")
            }
            configuration.incoming.resolutionResult.allComponents.forEach components@{ component ->
                val module = component.moduleVersion ?: return@components
                if (module.group.startsWith("androidx.compose.material") ||
                    module.group == "com.google.android.material") {
                    failures.add("${configuration.name}: $module")
                }
            }
        }
        check(failures.isEmpty()) { failures.distinct().joinToString("\n") }
        println("Material-free: checked ${configurationsToCheck.size} resolved classpaths")
    }
}
