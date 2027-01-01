plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "dev.opensanskriti"
    compileSdk = 35
    defaultConfig {
        applicationId = "dev.opensanskriti"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        // not signed: add your own signingConfig to publish a release
        release { isMinifyEnabled = true; isShrinkResources = true; proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro") }
        debug { applicationIdSuffix = ".debug" }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    testOptions { unitTests.isIncludeAndroidResources = true; unitTests.all { it.maxHeapSize = "2g"; it.systemProperty("robolectric.graphicsMode", "NATIVE"); it.systemProperty("shots", rootProject.file("build/shots").path); if (project.hasProperty("media")) it.systemProperty("media", rootProject.file("build/media").path) } }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}
/* data/ -> assets */
val packData by tasks.registering(Exec::class) {
    workingDir = rootDir
    commandLine("python3", "-B", "tools/build.py")
    inputs.dir("$rootDir/data"); inputs.dir("$rootDir/tools")
    outputs.dir("$projectDir/src/main/assets")
}
tasks.named("preBuild") { dependsOn(packData) }
dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation(platform("androidx.compose:compose-bom:2025.04.01"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    implementation(platform("androidx.compose:compose-bom:2025.04.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.glance:glance-appwidget:1.2.0")
}
