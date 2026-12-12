import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val localProperties = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
// Prefer CI/local environment values. Ignore the committed placeholder in gradle.properties.
val supabaseUrl = sequenceOf(System.getenv("SUPABASE_URL"), localProperties.getProperty("SUPABASE_URL")).firstOrNull { !it.isNullOrBlank() } ?: "https://fitgnxasgqezbffwibcg.supabase.co"
val supabasePublishableKey = sequenceOf(System.getenv("SUPABASE_PUBLISHABLE_KEY"), localProperties.getProperty("SUPABASE_PUBLISHABLE_KEY")).firstOrNull { !it.isNullOrBlank() } ?: ""
val mapsApiKey = sequenceOf(
    System.getenv("MAPS_API_KEY"),
    localProperties.getProperty("MAPS_API_KEY"),
    providers.gradleProperty("MAPS_API_KEY").orNull
).firstOrNull { !it.isNullOrBlank() && it != "YOUR_GOOGLE_MAPS_API_KEY" } ?: ""

android {
    namespace = "com.tajapp.nativeapp"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.tajapp.nativeapp"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        manifestPlaceholders["MAPS_API_KEY"] = mapsApiKey
        buildConfigField("boolean", "MAPS_API_KEY_CONFIGURED", mapsApiKey.isNotBlank().toString())
                        buildConfigField("String", "SUPABASE_URL", "\"${supabaseUrl}\"")
                        buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", "\"${supabasePublishableKey}\"")
        buildConfigField("boolean", "SUPABASE_CONFIGURED", supabasePublishableKey.isNotBlank().toString())
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.02.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-ui:1.5.1")
    implementation("com.google.android.gms:play-services-maps:19.1.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("com.google.maps.android:maps-compose:6.4.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("io.ktor:ktor-client-android:3.0.3")
    implementation("io.github.jan-tennert.supabase:auth-kt:3.1.4")
    implementation("io.github.jan-tennert.supabase:postgrest-kt:3.1.4")
    implementation("io.github.jan-tennert.supabase:realtime-kt:3.1.4")
    implementation("io.github.jan-tennert.supabase:storage-kt:3.1.4")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
