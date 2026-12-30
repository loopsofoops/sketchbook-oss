plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
val runNum = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
android {
    ndkVersion = "28.2.13676358"
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    defaultConfig {
        ndk { abiFilters.add("arm64-v8a") }
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
    namespace = "com.sketchbook.oss"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.sketchbook.oss"
        minSdk = 24
        targetSdk = 34
        versionCode = 300000000 + runNum
        versionName = "1.2.$runNum"
    }
    signingConfigs {
        create("release") {
            storeFile = file("release-key.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "android123"
            keyAlias = System.getenv("KEY_ALIAS") ?: "release"
            keyPassword = System.getenv("KEY_PASSWORD") ?: "android123"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs = freeCompilerArgs + listOf("-Xskip-metadata-version-check", "-Xskip-prerelease-check")
    }
}
dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}

// Stage the Android framework before the CI test JVM starts. Keep these JARs
// off the normal classpath and out of the APK. Local builds retain Maven resolution.
if (System.getenv("GITHUB_ACTIONS") == "true") {
    val sdkCache = gradle.gradleUserHomeDir.resolve("caches/sketchbook-oss/robolectric-4.14.1")
    val sdkScript = file("ci/prepare_robolectric.py")
    val prepareSdks = tasks.register<Exec>("prepareRobolectricSdks") {
        inputs.file(sdkScript)
        // Always validate the restored cache, including after an interrupted download.
        commandLine("python3", sdkScript.absolutePath, sdkCache.absolutePath)
    }
    tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
        dependsOn(prepareSdks)
        systemProperty("robolectric.offline", "true")
        systemProperty("robolectric.dependency.dir", sdkCache.absolutePath)
        systemProperty("robolectric.usePreinstrumentedJars", "true")
        testLogging {
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }
    }
}

// The existing workflow invokes assembleRelease directly.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
    maxHeapSize = "1g"
    testLogging { events("passed", "skipped", "failed") }
}
tasks.matching { it.name == "assembleRelease" }.configureEach {
    dependsOn("testDebugUnitTest")
}

// Exercise the same source used by JNI on the Linux build host.
if (System.getProperty("os.name").startsWith("Linux")) {
    val nativeTest = layout.buildDirectory.file("checks/ink_test")
    val compileInkTest = tasks.register<Exec>("compileInkTest") {
        inputs.files("src/main/cpp/ink.h","src/test/cpp/ink_test.cpp")
        outputs.file(nativeTest)
        doFirst { nativeTest.get().asFile.parentFile.mkdirs() }
        commandLine("g++","-std=c++20","-O2","-Isrc/main/cpp","src/test/cpp/ink_test.cpp",
            "-o", nativeTest.get().asFile.absolutePath)
    }
    val testInk = tasks.register<Exec>("testInk") {
        dependsOn(compileInkTest)
        commandLine(nativeTest.get().asFile.absolutePath)
    }
    tasks.matching { it.name == "assembleRelease" }.configureEach { dependsOn(testInk) }
}
