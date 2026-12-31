plugins {
    id("com.android.application") version "8.9.2"
    id("org.jetbrains.kotlin.android") version "2.1.20"
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.20"
}
android {
    namespace = "lab.duet"
    compileSdk = 35
    defaultConfig {
        applicationId = "local.duet.preview.d01a2cc4d"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("androidx.compose.ui:ui-test-junit4:1.8.2")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("org.robolectric:robolectric:4.14.1")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.runtime:runtime:1.8.2")
    implementation("androidx.compose.ui:ui:1.8.2")
    implementation("androidx.compose.foundation:foundation:1.8.2")
    implementation("androidx.compose.animation:animation:1.8.2")
    implementation("androidx.compose.ui:ui-tooling-preview:1.8.2")
    debugImplementation("androidx.compose.ui:ui-tooling:1.8.2") {
        exclude(group = "androidx.compose.material")
        exclude(group = "androidx.compose.material3")
    }
}
tasks.withType<Test>().configureEach {
    maxHeapSize = "2000m"
    maxParallelForks = 1
    testLogging { events("failed", "passed") }
}
val graphs = listOf("debugCompileClasspath","debugRuntimeClasspath","debugUnitTestCompileClasspath","debugUnitTestRuntimeClasspath")
tasks.register("recordGraphs") {
    doLast {
        for (graph in graphs) {
            val configuration = configurations.getByName(graph)
            val result = configuration.incoming.resolutionResult
            val missing = result.allDependencies.filterIsInstance<org.gradle.api.artifacts.result.UnresolvedDependencyResult>()
            check(missing.isEmpty()) { missing.joinToString { it.failure.message.orEmpty() } }
            val components = result.allComponents.mapNotNull {
                (it.id as? org.gradle.api.artifacts.component.ModuleComponentIdentifier)?.displayName
            }.distinct().sorted()
            val report = layout.buildDirectory.file("graphs/$graph.txt").get().asFile
            report.parentFile.mkdirs()
            report.writeText(components.joinToString("\n", prefix = "$graph (all resolved modules, flattened)\n", postfix = "\n") { "+--- $it" })
            check(components.any { it.startsWith("androidx.compose.ui:") })
            check(components.none { it.startsWith("androidx.compose.material") || it.startsWith("com.google.android.material:") })
            println("$graph ${components.size} components verified")
        }
    }
}
