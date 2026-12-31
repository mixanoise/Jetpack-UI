plugins {
    id("com.android.application") version "8.9.2"
    id("org.jetbrains.kotlin.android") version "2.1.20"
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.20"
}
android {
    namespace = "lab.round"
    compileSdk = 35
    defaultConfig {
        applicationId = "local.feedback.audit.d01a2cc4d"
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
    sourceSets.getByName("main").apply {
        java.srcDir(layout.buildDirectory.dir("generated/interaction/main"))
        res.srcDir(rootProject.file("../zerno/app/src/main/res"))
    }
    sourceSets.getByName("test").java.srcDir(layout.buildDirectory.dir("generated/interaction/test"))
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
// Compile the actual skill and app sources so the tests cannot drift to a private copy.
val syncInteractionSources by tasks.registering(Sync::class) {
    from(rootProject.file("../zerno/app/src/main/java/lab/round")) {
        include("Controls.kt", "Feedback.kt", "MenuPhoto.kt", "Product.kt")
        into("main")
    }
    from(rootProject.file("../../jetpack-ui/examples")) {
        include("AppComponents.kt", "AppEngineeringExamples.kt", "AppFeedback.kt", "AppMotionExamples.kt", "AppTheme.kt")
        into("main")
    }
    from(rootProject.file("../../jetpack-ui/examples")) {
        include("BatchPreviews.kt")
        into("test")
    }
    into(layout.buildDirectory.dir("generated/interaction"))
}
tasks.named("preBuild") { dependsOn(syncInteractionSources) }
tasks.matching { it.name.startsWith("compile") && it.name.endsWith("Kotlin") }.configureEach {
    dependsOn(syncInteractionSources)
}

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
    outputs.upToDateWhen { false }
    // Android's test_config.properties resolves the compiled resources relative to this module.
    workingDir(projectDir)
    testLogging.showStandardStreams = true
    testLogging.exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    systemProperty("robolectric.logging.enabled", "false")
}
