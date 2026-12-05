plugins {
    id("com.android.application")
}

// Single source of truth for releases: bump VERSION (e.g. v0.0.2).
val appVersionName = rootProject.file("VERSION").readText().trim()
val (major, minor, patch) = appVersionName.removePrefix("v").split(".").map(String::toInt)

android {
    namespace = "io.github.ndevlabs.lsb"
    compileSdk = 34

    defaultConfig {
        applicationId = "io.github.ndevlabs.lsb"
        minSdk = 29
        targetSdk = 34
        versionCode = major * 10000 + minor * 100 + patch
        versionName = appVersionName
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Provided by LSPosed / the Settings app at runtime, never packaged.
    compileOnly("de.robv.android.xposed:api:82")

    testImplementation("junit:junit:4.13.2")
}
