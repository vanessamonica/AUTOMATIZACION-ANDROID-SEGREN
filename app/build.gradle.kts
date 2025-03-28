plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.trabajo"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.trabajo"
        minSdk = 24
        targetSdk = 34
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
    implementation(libs.firebase.firestore)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    implementation(platform("com.google.firebase:firebase-bom:33.9.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation ("com.github.gcacace:signature-pad:1.3.1")
    implementation ("com.google.firebase:firebase-auth")
    implementation ("androidx.recyclerview:recyclerview:1.3.2")
    implementation ("com.google.android.material:material:1.11.0")
    implementation ("androidx.exifinterface:exifinterface:1.3.6")
    implementation ("androidx.cardview:cardview:1.0.0")
    implementation ("com.google.firebase:firebase-storage")
    implementation("com.google.firebase:firebase-appcheck-debug")
    implementation ("com.itextpdf:itext7-core:8.0.2")
    implementation ("com.itextpdf:kernel:8.0.2")
    implementation ("com.itextpdf:layout:8.0.2")
    implementation ("com.google.firebase:firebase-firestore:24.10.2")
    implementation ("com.google.android.gms:play-services-auth:20.7.0")
    implementation ("com.google.android.material:material:1.6.1")
    implementation ("androidx.core:core:1.9.0")
    implementation ("com.google.android.gms:play-services-base:18.2.0")


//    implementation( platform('com.google.firebase:firebase-bom:33.4.0')) // Versión más reciente
//    implementation( 'com.google.firebase:firebase-auth')
//    implementation( 'com.google.firebase:firebase-firestore')
//    implementation( 'com.google.android.gms:play-services-auth:21.2.0')
}

apply(plugin = "com.google.gms.google-services")
