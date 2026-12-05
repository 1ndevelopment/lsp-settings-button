plugins {
    id("com.android.application")
}

android {
    namespace = "io.github.ndevlabs.lsb"
    compileSdk = 34

    defaultConfig {
        applicationId = "io.github.ndevlabs.lsb"
        minSdk = 29
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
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
