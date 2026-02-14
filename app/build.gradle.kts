plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.pln.delogistics"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.pln.delogistics"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // ✅ Volley untuk networking
    implementation("com.android.volley:volley:1.2.1")

    // ✅ ZXing untuk QR scanner
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // ✅ iText PDF
    implementation("com.itextpdf:kernel:7.1.15")
    implementation("com.itextpdf:layout:7.1.15")

    // ✅ Glide untuk gambar dari URL
    implementation("com.github.bumptech.glide:glide:4.16.0")
    // ✅ Room Database
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

}