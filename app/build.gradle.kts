import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Release signing comes from keystore.properties at the repo root (gitignored):
// storeFile, storePassword, keyAlias, keyPassword. Without the file the release build
// is unsigned, which is fine for CI compiles and wrong for an upload.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.aweagle.arrowbloom"
    // Google Play requires new apps and updates to target the previous year's API level by
    // 31 August; from 31 Aug 2026 that is API 36. The annual bump is a release blocker.
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aweagle.arrowbloom"
        minSdk = 26
        targetSdk = 36
        // 1 = 1.0.0 launch series; 5 = 1.0.1 offline-safe 2,000-level engagement update for closed testers.
        versionCode = 5
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }

        // 1.0.1 ships 100% offline with zero ad/analytics/billing SDKs so Play Data Safety & No-Ads remain intact during closed testing.
        buildConfigField("boolean", "ADS_ENABLED", "false")
        buildConfigField("boolean", "ANALYTICS_ENABLED", "false")
        buildConfigField("boolean", "BILLING_ENABLED", "false")
        buildConfigField("String", "STORE_URL", "\"https://play.google.com/store/apps/details?id=com.aweagle.arrowbloom\"")
        buildConfigField("String", "PRIVACY_POLICY_URL", "\"https://ajay-waghmare.github.io/app-policy/arrow-bloom-privacy.html\"")
    }

    signingConfigs {
        create("release") {
            if (keystoreProps.isNotEmpty()) {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (keystoreProps.isNotEmpty()) signingConfig = signingConfigs.getByName("release")
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            // en-XA pseudolocale shows any string that is still hardcoded.
            isPseudoLocalesEnabled = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = true
        disable += "MissingTranslation"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2")
    implementation("androidx.activity:activity-compose:1.9.0")

    // Compose UI + Material 3
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Unit tests
    testImplementation("junit:junit:4.13.2")
}
