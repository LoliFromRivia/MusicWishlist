import java.util.Properties

plugins { id("com.android.application") }
val env = Properties().apply {
    val file = rootProject.file(".env")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    buildFeatures { buildConfig = true }
    namespace = "ua.wishlist.music"
    compileSdk = 35
    defaultConfig {
        applicationId = "ua.wishlist.music"
        minSdk = 26
        targetSdk = 34
        versionCode = 6
        buildConfigField("String", "CONTACT_EMAIL", "\"${env.getProperty("CONTACT_EMAIL", "").trim()}\"")
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")
}
