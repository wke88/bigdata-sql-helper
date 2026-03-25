import org.antlr.v4.gradle.AntlrTask
import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.25"
    id("org.jetbrains.intellij.platform") version "2.1.0"
    id("antlr")
}

group = providers.gradleProperty("pluginGroup").get()
version = providers.gradleProperty("pluginVersion").get()

kotlin {
    jvmToolchain(17)
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

// ANTLR4 grammar source generation
val generateGrammarSource by tasks.existing(AntlrTask::class) {
    maxHeapSize = "128m"
    arguments = listOf(
        "-visitor", "-listener", "-long-messages",
        "-package", "com.github.bigdatasql.antlr"
    )
    outputDirectory = layout.buildDirectory
        .dir("generated/sources/antlr/main/java/com/github/bigdatasql/antlr")
        .get().asFile
}

sourceSets {
    main {
        java.srcDir(layout.buildDirectory.dir("generated/sources/antlr/main/java"))
        // ANTLR plugin's default source directory is src/main/antlr — no explicit config needed.
        // The withConvention(AntlrSourceSet) API was removed in Gradle 8.x.
    }
}

dependencies {
    intellijPlatform {
        intellijIdeaCommunity(providers.gradleProperty("platformVersion").get())
        pluginVerifier()
        zipSigner()
        testFramework(TestFrameworkType.Platform)
    }

    // ANTLR4 code generation (compile-time)
    antlr("org.antlr:antlr4:4.13.2")
    // ANTLR4 runtime (needed at runtime for the generated parser/lexer)
    implementation("org.antlr:antlr4-runtime:4.13.2")
    // ANTLR IntelliJ Adaptor (for ANTLR ↔ IntelliJ PSI integration)
    implementation("org.antlr:antlr-intellij-adaptor:0.1")

    // Local JAR dependencies (same as Spark SQL Helper reference plugin)
    implementation(fileTree("lib") { include("*.jar") })

    // JSON parsing for schema & function docs
    implementation("com.google.code.gson:gson:2.10.1")

    testImplementation("junit:junit:4.13.2")
}

intellijPlatform {
    pluginConfiguration {
        name = providers.gradleProperty("pluginName").get()
        ideaVersion {
            sinceBuild = providers.gradleProperty("sinceBuild").get()
            untilBuild = providers.gradleProperty("untilBuild").get()
        }
    }
    pluginVerification {
        ides {
            recommended()
        }
    }
}

tasks {
    compileKotlin {
        dependsOn(generateGrammarSource)
    }
    compileJava {
        dependsOn(generateGrammarSource)
    }
    compileTestKotlin {
        dependsOn(generateGrammarSource)
    }
    test {
        useJUnit()
    }
}
