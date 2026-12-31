plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("ru.ok.tracer") version "1.7.0"
    id("dev.detekt")
}

detekt {
    // Establish a report-only baseline first; findings are retained as CI artifacts.
    // Promote selected rules to blocking after the current 2,145 findings are triaged.
    ignoreFailures = true
}

// The CycloneDX plugin is applied at the root so the build can create an aggregate
// SBOM. Configure the app's direct SBOM to cover its resolvable Android dependency
// configurations and fail rather than silently omitting unresolved artifacts.
tasks.named<org.cyclonedx.gradle.CyclonedxDirectTask>("cyclonedxDirectBom") {
    projectType = org.cyclonedx.model.Component.Type.APPLICATION
    includeConfigs = listOf("releaseRuntimeClasspath")
    failOnUnresolvedDependencies = true
}

val tracerAppToken = providers.environmentVariable("TRACER_APP_TOKEN").orNull.orEmpty()
val tracerPluginToken = providers.environmentVariable("TRACER_PLUGIN_TOKEN").orNull.orEmpty()
val tracerConfigured = tracerAppToken.isNotBlank() && tracerPluginToken.isNotBlank()
val tracerSmokeTestEnabled = providers.environmentVariable("TRACER_SMOKE_TEST").orNull
    ?.equals("true", ignoreCase = true) == true

tracer {
    create("defaultConfig") {
        if (tracerConfigured) {
            appToken = tracerAppToken
            pluginToken = tracerPluginToken
            uploadMapping = true
            uploadRetryCount = 2
            dontFailOnUploadFailure = true
            environment = "production"
        } else {
            // The Tracer Gradle plugin requires non-null token fields even when
            // isDisabled is true. Use non-secret all-zero sentinels for local/PR
            // builds; upload is disabled and the runtime SDK will not initialize.
            appToken = "00000000-0000-0000-0000-000000000000"
            pluginToken = "00000000-0000-0000-0000-000000000000"
            isDisabled = true
            uploadMapping = false
            environment = "development"
        }
    }
    create("debug") {
        isDisabled = true
        uploadMapping = false
        environment = "development"
    }
}

android {
    namespace = "com.dachamate.app"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.dachamate.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("boolean", "TRACER_ENABLED", tracerConfigured.toString())
        buildConfigField("boolean", "TRACER_SMOKE_TEST", tracerSmokeTestEnabled.toString())
    }

    buildTypes {
        debug {
            // Use AGP's standard per-run debug keystore; never require a checked-in key.
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
            val keystorePath = providers.environmentVariable("ANDROID_KEYSTORE_PATH").orNull
            if (!keystorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.create("release") {
                    storeFile = file(keystorePath)
                    storePassword = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD").orNull
                    keyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS").orNull
                    keyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD").orNull
                }
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(platform("ru.ok.tracer:tracer-platform:1.7.0"))
    implementation("ru.ok.tracer:tracer-crash-report")
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.google.zxing:core:3.5.3")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation(platform("androidx.compose:compose-bom:2026.12.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:rules:1.6.1")
}
