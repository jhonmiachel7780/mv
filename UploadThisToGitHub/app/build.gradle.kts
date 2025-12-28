plugins {
    id("com.android.library")
    id("kotlin-android")
}

android {
    namespace = "com.antigravity.tamilmv"
    compileSdk = 34

    defaultConfig {
        minSdk = 26
    }
    
    sourceSets {
        getByName("main") {
            java.srcDirs("src/main/kotlin")
            resources.srcDirs("src/main/resources")
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation("com.github.recloudstream:cloudstream:pre-release")
    implementation("org.jsoup:jsoup:1.17.2")
}

tasks.register<Zip>("make") {
    from(layout.buildDirectory.dir("intermediates/javac/debug/classes"))
    from("src/main/resources")
    into("")
    archiveFileName.set("CloudstreamExample.cs3")
}
