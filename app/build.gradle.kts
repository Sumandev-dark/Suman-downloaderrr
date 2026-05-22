import java.net.URI
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.chaquo.python")
}

android {
    namespace = "com.darkk.edge"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.darkk.edge"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    chaquopy {
        defaultConfig {
            version = "3.11"
            pip {
                install("yt-dlp")
            }
        }
    }

    flavorDimensions += "abi"
    productFlavors {
        create("universal") {
            dimension = "abi"
            ndk {
                abiFilters.addAll(listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64"))
            }
        }
        create("arm64") {
            dimension = "abi"
            ndk {
                abiFilters.addAll(listOf("arm64-v8a"))
            }
        }
    }

    signingConfigs {
        create("release") {
            storeFile = file("C:/sign/flaggy.jks")
            storePassword = "Dark@336"
            keyAlias = "key0"
            keyPassword = "Dark@336"
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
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
        compose = true
    }
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    
    // Navigation & Image Loading
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("io.coil-kt:coil-compose:2.6.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
    
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

fun deleteDirectoryRecursively(path: Path) {
    if (Files.isDirectory(path)) {
        Files.list(path).use { stream ->
            stream.forEach { child ->
                deleteDirectoryRecursively(child)
            }
        }
    }
    Files.delete(path)
}

fun trimStdlibZip(zipFile: java.io.File) {
    if (!zipFile.exists()) return
    println("Trimming stdlib zip: ${zipFile.absolutePath}")
    try {
        val uri = URI.create("jar:" + zipFile.toURI().toString())
        val env = mapOf("create" to "false")
        FileSystems.newFileSystem(uri, env).use { fs ->
            val root = fs.getPath("/")
            val filesToDelete = mutableListOf<Path>()
            Files.list(root).use { paths ->
                paths.forEach { path ->
                    val name = path.fileName.toString()
                    val shouldDelete = name == "unittest" ||
                                       name == "turtledemo" ||
                                       name == "tkinter" ||
                                       name == "pydoc_data" ||
                                       name == "lib2to3" ||
                                       name == "idlelib" ||
                                       name == "ensurepip" ||
                                       name == "distutils" ||
                                       name == "pydoc.pyc" ||
                                       name == "pdb.pyc" ||
                                       name == "pstats.pyc" ||
                                       name == "difflib.pyc" ||
                                       name == "doctest.pyc" ||
                                       name == "profile.pyc" ||
                                       name == "cProfile.pyc" ||
                                       name == "imaplib.pyc" ||
                                       name == "ftplib.pyc" ||
                                       name == "smtpd.pyc" ||
                                       name == "smtplib.pyc" ||
                                       name == "nntplib.pyc" ||
                                       name == "poplib.pyc" ||
                                       name == "telnetlib.pyc" ||
                                       name == "wsgiref" ||
                                       name == "xmlrpc" ||
                                       name == "dbm"
                    if (shouldDelete) {
                        filesToDelete.add(path)
                    }
                }
            }
            var deletedCount = 0
            filesToDelete.forEach { path ->
                try {
                    if (Files.isDirectory(path)) {
                        deleteDirectoryRecursively(path)
                    } else {
                        Files.delete(path)
                    }
                    deletedCount++
                } catch (e: Exception) {
                    println("Failed to delete stdlib path $path: ${e.message}")
                }
            }
            println("Trimmed $deletedCount unused modules from stdlib zip.")
        }
    } catch (e: Exception) {
        println("Error trimming stdlib zip ${zipFile.name}: ${e.message}")
        e.printStackTrace()
    }
}

tasks.configureEach {
    if (name.contains("Python") && name.endsWith("Assets")) {
        doLast {
            val pythonDir = file("${project.layout.buildDirectory.asFile.get()}/python")
            if (pythonDir.exists()) {
                pythonDir.walkTopDown().forEach { file ->
                    if (file.name == "stdlib-common.imy") {
                        trimStdlibZip(file)
                    }
                }
            }
        }
    }
    if (name.startsWith("merge") && name.endsWith("Assets")) {
        doLast {
            val intermediatesAssetsDir = file("${project.layout.buildDirectory.asFile.get()}/intermediates/assets")
            if (intermediatesAssetsDir.exists()) {
                println("Trimming merged assets in: ${intermediatesAssetsDir.absolutePath}")
                intermediatesAssetsDir.walkTopDown().forEach { file ->
                    if (file.name == "stdlib-common.imy") {
                        trimStdlibZip(file)
                    }
                }
            }
        }
    }
}



