plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.simats.gcode"
    compileSdk = 36
    
    defaultConfig {
        applicationId = "com.simats.gcode"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // CameraX dependencies
    val cameraxVersion = "1.5.2" // Use val for Kotlin
    implementation("androidx.camera:camera-core:${cameraxVersion}")
    implementation("androidx.camera:camera-camera2:${cameraxVersion}")
    implementation("androidx.camera:camera-lifecycle:${cameraxVersion}")
    implementation("androidx.camera:camera-view:${cameraxVersion}")

    // Glide
    implementation("com.github.bumptech.glide:glide:4.14.2")
    annotationProcessor("com.github.bumptech.glide:compiler:4.14.2")

    // Preferences
    implementation("androidx.preference:preference-ktx:1.2.0")

    // CircleImageView
    implementation("de.hdodenhof:circleimageview:3.1.0")

    // SVG and TIFF support
    implementation("com.caverock:androidsvg-aar:1.4")

    // USB Serial for CNC (PROVEN LIBRARY)
    implementation("com.github.mik3y:usb-serial-for-android:3.8.0")
}

