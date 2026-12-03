plugins { id("com.android.application") }
android {
 namespace = "br.dnacabuloso.studio"
 compileSdk = 35
 defaultConfig { applicationId = "br.dnacabuloso.studio"; minSdk = 29; targetSdk = 34; versionCode = 12; versionName = "12.0" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies {
 implementation("androidx.media3:media3-transformer:1.5.1")
 implementation("androidx.media3:media3-effect:1.5.1")
}
