plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.plugin.compose")
}

android {
  namespace = "foss.pragmaticlogic.app"
  compileSdk = 36 
  buildFeatures { compose = true }

defaultConfig {
  applicationId = "foss.pragmaticlogic.app"
  minSdk = 26
  targetSdk = 36
  versionCode = 1
  versionName = "1.0"


 testInstrumentationRunner =
"androidx.test.runner.AndroidJUnitRunner"
  }
  buildTypes {
  release {
  isMinifyEnabled = false
  proguardFiles(
  getDefaultProguardFile("proguard-android-optimize.txt"),"proguard-rules.pro"
  )
  }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

  kotlin {
    compilerOptions {
      jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
  }
}


dependencies {
  implementation(platform("androidx.compose:compose-bom:2026.08.00"))
  implementation("androidx.compose.ui:ui")
  implementation("androidx.compose.material3:material3")
  implementation("androidx.activity:activity-compose")
  testImplementation("junit:junit:4.13.2")
  androidTestImplementation("androidx.test.ext:junit:1.1.5")
  androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")}