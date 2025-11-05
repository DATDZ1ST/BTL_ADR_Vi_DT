plugins {
    alias(libs.plugins.android.application)
    //Thêm plugin Google Services
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.btl_adr_vi_dt"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.btl_adr_vi_dt"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField(
            "String",
            "FIREBASE_DB_URL",
            "\"https://btl-adr-vi-dt-default-rtdb.firebaseio.com\""
        )
        buildConfigField(
            "String",
            "FIREBASE_APP_ID",
            "\"1:559693348551:android:b49c9829eed7e1075548e2\""
        )
        buildConfigField(
            "String",
            "FIREBASE_PROJECT_ID",
            "\"btl-adr-vi-dt\""
        )
        buildConfigField(
            "String",
            "FIREBASE_API_KEY",
            "\"AIzaSyD0kmdY8rxmk-HMfXDw0PWHoJqzq38SF1o\""
        )
        buildConfigField(
            "String",
            "FIREBASE_SENDER_ID",
            "\"559693348551\""
        )
        buildConfigField(
            "String",
            "FIREBASE_STORAGE_BUCKET",
            "\"btl-adr-vi-dt.firebasestorage.app\""
        )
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
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)


    // Firebase dependencies
//    implementation("com.google.firebase:firebase-auth:22.3.0")
//    implementation("com.google.firebase:firebase-database:20.3.0")
//    implementation("com.google.firebase:firebase-storage:20.3.0")

    implementation("androidx.core:core-ktx:1.13.1")

    // Firebase dependencies
    implementation(platform("com.google.firebase:firebase-bom:33.2.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-storage")


    // ... (các libs bạn đã có + Firebase)
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // ZXing QR
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    implementation("com.google.zxing:core:3.5.2")


    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
