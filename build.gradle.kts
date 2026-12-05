import xyz.jpenilla.runtask.task.AbstractRun

plugins {
    java
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

// Version shown by /version <plugin>: "git-<short commit>", so the server owner can see which commit is running.
// Falls back to "dev" when there is no git repo or no commit yet.
version = runCatching {
    "git-" + providers.exec { commandLine("git", "rev-parse", "--short", "HEAD") }
        .standardOutput.asText.get().trim()
}.getOrDefault("dev")

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // Newest Paper 26.3 API build. Paper 26.x versions look like "26.3.build.273-stable" (no -R0.1-SNAPSHOT).
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.release = 25
    }

    // Fills ${name} and ${version} in plugin.yml.
    processResources {
        val props = mapOf("name" to rootProject.name, "version" to project.version.toString())
        inputs.properties(props)
        filteringCharset = "UTF-8"
        filesMatching("plugin.yml") {
            expand(props)
        }
    }

    // Fixed jar name with no version, e.g. build/libs/ExamplePlugin.jar. The server's update script relies on this.
    jar {
        archiveFileName = "${rootProject.name}.jar"
    }

    runServer {
        minecraftVersion("26.3")

        // Plugins the real server runs, so your test server matches it.
        // The server owner keeps this list up to date.
        downloadPlugins {
            // Modrinth: project slug + version ID (check the ID on the Modrinth version page)
            // modrinth("luckperms", "v5.5.17-bukkit")
            // Hangar: project name + version
            // hangar("squaremap", "1.3.4")
            // Direct download link
            // url("https://download.luckperms.net/1600/bukkit/loader/LuckPerms-Bukkit-5.5.17.jar")
        }

        // On the first run, copy the shared settings into run/. Delete run/server.properties to get them again.
        val template = layout.projectDirectory.file("dev-server/server.properties").asFile
        val target = layout.projectDirectory.file("run/server.properties").asFile
        doFirst {
            if (!target.exists()) {
                target.parentFile.mkdirs()
                template.copyTo(target)
            }
        }
    }

    // Hot swap: run the test server on JetBrains Runtime with enhanced class redefinition,
    // so changes like added methods or fields can be reloaded without a restart.
    // Gradle downloads JetBrains Runtime 25 automatically the first time.
    withType<AbstractRun>().configureEach {
        javaLauncher = project.javaToolchains.launcherFor {
            vendor = JvmVendorSpec.JETBRAINS
            languageVersion = JavaLanguageVersion.of(25)
        }
        jvmArgs("-XX:+AllowEnhancedClassRedefinition")
    }
}
