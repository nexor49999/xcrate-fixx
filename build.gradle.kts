plugins {
    java
}

group = "dev.xcrate"
version = "0.2.1"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // Provided by the Paper server at runtime; do not shade the server API into the plugin.
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

// Make the intended layout explicit instead of silently relying on implicit defaults.
sourceSets {
    named("main") {
        java.setSrcDirs(listOf("src/main/java"))
        resources.setSrcDirs(listOf("src/main/resources"))
    }
    named("test") {
        java.setSrcDirs(listOf("src/test/java"))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
}

// Gradle reports NO-SOURCE as a successful skip. For this plugin that can create an
// empty JAR, so fail with an actionable message when a required file was not checked out.
val verifySourceLayout by tasks.registering {
    group = "verification"
    description = "Verifies that the Xcrate production and self-test Java sources are present."
    doLast {
        val requiredFiles = listOf(
            file("src/main/java/dev/xcrate/XcratePlugin.java"),
            file("src/main/java/dev/xcrate/RewardOdds.java"),
            file("src/main/resources/plugin.yml"),
            file("src/main/resources/config.yml"),
            file("src/test/java/dev/xcrate/RewardOddsSelfTest.java")
        )
        val missing = requiredFiles.filterNot { it.isFile }
        if (missing.isNotEmpty()) {
            throw GradleException(
                "Xcrate source layout is incomplete. Missing file(s):\n" +
                    missing.joinToString("\n") { " - ${it.relativeTo(projectDir)}" } +
                    "\nCommit/extract the complete project and run Gradle from the directory containing build.gradle.kts."
            )
        }

        val mainSources = fileTree("src/main/java") { include("**/*.java") }.files
        val testSources = fileTree("src/test/java") { include("**/*.java") }.files
        if (mainSources.isEmpty() || testSources.isEmpty()) {
            throw GradleException(
                "Xcrate Java sources were not discovered. Expected files under src/main/java and src/test/java. " +
                    "Project directory: $projectDir"
            )
        }
    }
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(verifySourceLayout)
}

tasks.named<JavaCompile>("compileTestJava") {
    dependsOn(verifySourceLayout)
}

tasks.register<JavaExec>("verifyOdds") {
    group = "verification"
    description = "Runs deterministic reward percentage and distribution checks."
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("dev.xcrate.RewardOddsSelfTest")
    doFirst {
        val expectedClass = "dev/xcrate/RewardOddsSelfTest.class"
        val classWasCompiled = sourceSets["test"].output.classesDirs.files.any { outputDir ->
            outputDir.resolve(expectedClass).isFile
        }
        if (!classWasCompiled) {
            throw GradleException(
                "RewardOddsSelfTest was not compiled. Check src/test/java/dev/xcrate/RewardOddsSelfTest.java " +
                    "and the compileTestJava output before running verifyOdds."
            )
        }
    }
}

tasks.named("check") {
    dependsOn("verifyOdds")
}

tasks.named<Jar>("jar") {
    archiveBaseName.set("Xcrate")
    archiveVersion.set(project.version.toString())
}
