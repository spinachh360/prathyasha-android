plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
}

android {
  namespace = "com.prathyasha.prayer"
  compileSdk = 36
  defaultConfig {
    applicationId = "com.prathyasha.prayer"
    minSdk = 24
    targetSdk = 36
    versionCode = 5
    versionName = "1.3.1"
  }

  signingConfigs {
    val ksPath = System.getenv("RELEASE_KEYSTORE_PATH")
    val ksPassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
    val keyAliasEnv = System.getenv("RELEASE_KEY_ALIAS")
    val keyPasswordEnv = System.getenv("RELEASE_KEY_PASSWORD")
    // Detect release tasks including Gradle camel-case abbreviations
    // (e.g. `aR`, `asR`, `bR` for assembleRelease/bundleRelease), where the
    // capital R is the abbreviated "Release" word. A plain
    // contains("Release") check would let `aR` produce an unsigned APK.
    val isReleaseTaskRequested = gradle.startParameter.taskNames.any { task ->
      val segment = task.substringAfterLast(':')
      segment.contains("Release", ignoreCase = true) ||
        segment.matches(Regex("^[a-z]+R[a-z]*$"))
    }

    if (!ksPath.isNullOrBlank()) {
      create("release") {
        storeFile = file(ksPath)
        storePassword = ksPassword
        keyAlias = keyAliasEnv
        keyPassword = keyPasswordEnv
      }
    } else if (isReleaseTaskRequested) {
      throw GradleException(
        "Release signing is required: set RELEASE_KEYSTORE_PATH, RELEASE_KEYSTORE_PASSWORD, " +
          "RELEASE_KEY_ALIAS, and RELEASE_KEY_PASSWORD. Refusing to fall back to debug signing."
      )
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.findByName("release")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    aidl = false
    buildConfig = false
    shaders = false
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

kotlin {
  compilerOptions {
    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
  }
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)
}
