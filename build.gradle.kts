plugins {
    `java-library`
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.versions)
    `maven-publish`
    application
}

group = "com.github.jactor-rises"
val cliVersion = providers.gradleProperty("version").orNull?.trim()
version = cliVersion.takeIf { !it.isNullOrBlank() } ?: "4.0.0-SNAPSHOT"

dependencies {
    api(libs.swagger.annotations)
    implementation(platform(libs.spring.boot.dependencies))

    implementation(libs.jackson.databind)
    implementation(libs.jackson.module.kotlin)
    implementation(libs.spring.security.crypto)
    implementation(libs.spring.security.oauth2.jose)
    implementation(libs.uuid.generator)

    testImplementation(libs.assertk)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.junit.platform.suite)
    testImplementation(libs.io.mockk)
    testImplementation(libs.reactor.core)
}

application {
    mainClass = "com.github.jactor.rises.shared.JwtTokenProviderKt"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.jvm.get().toInt())
    }

    withSourcesJar()
}

repositories {
    gradlePluginPortal()
    mavenCentral()
    mavenLocal()
}

tasks.register("printVersion") {
    doLast { println(project.version) }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
    }
}

tasks {
    val ktlintFormatAndCheck = register("ktlintFormatAndCheck") {
        description = "Run ktlintFormat and ktlintCheck before testing (and commit)"
        dependsOn("ktlintFormat", "ktlintCheck")
    }

    named("ktlintCheck") {
        mustRunAfter("ktlintFormat")
    }

    test {
        useJUnitPlatform()

        jvmArgs("--add-opens", "java.base/java.lang.reflect=ALL-UNNAMED")
        exclude("**/RunCucumberTest*")
        dependsOn(ktlintFormatAndCheck)

        testLogging {
            events("passed", "skipped", "failed")
            showStandardStreams = true
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }
    }
}

publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/jactor-rises/jactor-shared")

            credentials {
                username = System.getenv("GITHUB_USERNAME")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }

    publications {
        register<MavenPublication>("gpr") {
            from(components["java"])

            groupId = project.group.toString()
            artifactId = project.name
            version = providers.exec {
                commandLine("git", "describe", "--abbrev=0")
                isIgnoreExitValue = true
            }.standardOutput.asText.map { output ->
                output.trim().removePrefix("v").ifEmpty { project.version.toString() }
            }.get()
        }
    }
}
