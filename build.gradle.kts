plugins {
    java
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

group = "me.raja.mobhead"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.1-R0.1-SNAPSHOT")
    // Optional: annotations for nullability
    compileOnly("org.jetbrains:annotations:24.1.0")
}

tasks.processResources {
    filesMatching("plugin.yml") {
        expand(
            "name" to project.name,
            "version" to project.version,
            "main" to "me.raja.mobhead.mobheadplugin"
        )
    }
}

// Ensure UTF-8 encoding
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
