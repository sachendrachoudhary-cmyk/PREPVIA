import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

fun buildConfigString(value: String): String =
  "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""

val prepviaGatewayDevelopmentUrl = providers.gradleProperty("PREPVIA_GATEWAY_DEVELOPMENT_URL")
  .orElse("http://10.0.2.2:8080/v1/ai").get()
val prepviaGatewayStagingUrl = providers.gradleProperty("PREPVIA_GATEWAY_STAGING_URL").orElse("").get()
val prepviaGatewayProductionUrl = providers.gradleProperty("PREPVIA_GATEWAY_PRODUCTION_URL").orElse("").get()

val firebaseProjectId = providers.gradleProperty("PREPVIA_FIREBASE_PROJECT_ID").orNull
  ?.takeIf { it.matches(Regex("[a-z][a-z0-9-]{4,28}[a-z0-9]")) }.orEmpty()

val releaseKeystorePath = System.getenv("KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
val releaseStorePassword = System.getenv("STORE_PASSWORD")?.takeIf { it.isNotBlank() }
val releaseKeyAlias = System.getenv("KEY_ALIAS")?.takeIf { it.isNotBlank() }
val releaseKeyPassword = System.getenv("KEY_PASSWORD")?.takeIf { it.isNotBlank() }

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.aistudio.neetteachingengine.kpvztx"
    minSdk = 24
    targetSdk = 36
    versionCode = 2
    versionName = "1.1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    buildConfigField("String", "PREPVIA_FIREBASE_PROJECT_ID", buildConfigString(firebaseProjectId))
    buildConfigField("boolean", "PREPVIA_GOOGLE_SIGN_IN_ENABLED",
        (providers.gradleProperty("PREPVIA_GOOGLE_SIGN_IN_ENABLED").orNull == "true").toString())
    buildConfigField("String", "PREPVIA_GATEWAY_DEVELOPMENT_URL", buildConfigString(""))
    buildConfigField("String", "PREPVIA_GATEWAY_STAGING_URL", buildConfigString(prepviaGatewayStagingUrl))
    buildConfigField("String", "PREPVIA_GATEWAY_PRODUCTION_URL", buildConfigString(prepviaGatewayProductionUrl))
  }

  signingConfigs {
    if (releaseKeystorePath != null && releaseStorePassword != null &&
        releaseKeyAlias != null && releaseKeyPassword != null) {
      create("release") {
        val releaseStore = file(releaseKeystorePath)
        require(releaseStore.isFile) { "The externally supplied release keystore is unavailable." }
        storeFile = releaseStore
        storePassword = releaseStorePassword
        keyAlias = releaseKeyAlias
        keyPassword = releaseKeyPassword
      }
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Without all four external inputs the release variant is unsigned.
      signingConfig = signingConfigs.findByName("release")
    }
    debug {
      val couponPublicKey = providers.gradleProperty("PREPVIA_COUPON_TEST_PUBLIC_KEY").orElse("").get().trim()
      require(couponPublicKey.isEmpty() || couponPublicKey.matches(Regex("[A-Za-z0-9+/]+={0,2}"))) {
        "PREPVIA_COUPON_TEST_PUBLIC_KEY must be a Base64-encoded X.509 public key."
      }
      val prepviaDevBuild = providers.gradleProperty("PREPVIA_DEV_BUILD").orElse("false").get().toBoolean()

      require(!prepviaDevBuild || couponPublicKey.isEmpty()) {
        "PREPVIA DEV and coupon development variants cannot be combined."
      }

      if (prepviaDevBuild) {
        applicationIdSuffix = ".dev"
        versionNameSuffix = "-dev"
        resValue("string", "app_name", "PREPVIA DEV")
      } else if (couponPublicKey.isNotEmpty()) {
        applicationIdSuffix = ".coupondev"
      }
      buildConfigField("String", "PREPVIA_COUPON_TEST_PUBLIC_KEY", buildConfigString(couponPublicKey))
      buildConfigField("String", "PREPVIA_GATEWAY_DEVELOPMENT_URL", buildConfigString(prepviaGatewayDevelopmentUrl))
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    resValues = true
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Keep the existing plugin limited to the checked-in documentation template.
secrets {
  propertiesFileName = ".env.example"
  defaultPropertiesFileName = ".env.example"
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  // implementation(libs.coil.compose)
  implementation(libs.converter.moshi)
  implementation(libs.firebase.ai)
  // Uncomment to use Firestore:
  // implementation(libs.firebase.firestore)

  implementation(libs.firebase.auth)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play.services)
  implementation(libs.googleid)
  implementation(libs.firebase.appcheck.recaptcha)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}
