plugins {
    // Lets Gradle download the right JDKs on its own (JDK 25 for compiling,
    // JetBrains Runtime 25 for the hot-swap test server).
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// This is your plugin's name. It's also the jar's name: build/libs/ExamplePlugin.jar
rootProject.name = "ExamplePlugin"
