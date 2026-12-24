// :wallpaper is "Hyle Worlds", the live wallpaper built on Hyle. The worlds are GLSL ES 3.00 files in
// src/main/assets/worlds; the settings screen is Compose, from the :hyle components.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.asystemofcells.hyle.worlds"
    compileSdk = 36

    defaultConfig {
        // Permanent once a build is uploaded to Google Play. The code keeps its own package, above.
        applicationId = "com.asoc.hyleworlds"
        minSdk = 31
        targetSdk = 36
        versionCode = 2
        versionName = "2.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        // A throwaway key kept in the repo, so one test build installs over the last. It signs only the
        // ".test" app below and is never used for a store upload.
        create("sideload") {
            storeFile = file("sideload.keystore")
            storePassword = "hyle-worlds-test"
            keyAlias = "sideload"
            keyPassword = "hyle-worlds-test"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
        // What to put on a phone: built exactly like the release, so the frame rate is the real one, but
        // under its own ID so it sits beside a store copy and settles nothing about the final one.
        create("sideload") {
            initWith(getByName("release"))
            applicationIdSuffix = ".test"
            versionNameSuffix = "-test"
            signingConfig = signingConfigs.getByName("sideload")
            matchingFallbacks += "release"
        }
        debug { applicationIdSuffix = ".debug" }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

/** Takes the family from /fonts at build time, so the app always wears the faces this repo ships. */
abstract class CopyFaces : DefaultTask() {
    @get:InputFiles abstract val faces: ConfigurableFileCollection
    @get:Input abstract val names: ListProperty<String>
    @get:OutputDirectory abstract val out: DirectoryProperty

    @TaskAction fun run() {
        val dir = out.get().dir("font").asFile.apply { deleteRecursively(); mkdirs() }
        faces.files.zip(names.get()).forEach { (f, n) -> f.copyTo(File(dir, "$n.ttf"), overwrite = true) }
    }
}

val copyFaces = tasks.register<CopyFaces>("copyFaces") {
    val dir = rootProject.layout.projectDirectory.dir("fonts")
    faces.from(
        dir.file("HyleDeco/fonts/ttf/HyleDeco-Regular.ttf"),
        dir.file("HylePrint/fonts/ttf/HylePrint-Regular.ttf"),
        dir.file("HylePrint/fonts/ttf/HylePrint-Medium.ttf"),
    )
    names.set(listOf("hyle_deco", "hyle_print", "hyle_print_medium"))
}
androidComponents.onVariants { v -> v.sources.res?.addGeneratedSourceDirectory(copyFaces, CopyFaces::out) }

dependencies {
    implementation(project(":hyle"))
    implementation(libs.androidx.core.ktx)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
}
