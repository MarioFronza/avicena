plugins {
    alias(libs.plugins.spotless) apply false
}

val catalog = libs

allprojects {
    group = "br.udesc.ceavi.progii"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "com.diffplug.spotless")

    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion.set(JavaLanguageVersion.of(25))
    }

    tasks.withType<Test> {
        useJUnitPlatform {
            if (providers.gradleProperty("unit").isPresent) excludeTags("integration")
        }
        testLogging { events("failed") }
        systemProperty("api.version", "1.41")
    }

    dependencies {
        "testImplementation"(platform(catalog.junit.bom))
        "testImplementation"(catalog.junit.jupiter)
        "testRuntimeOnly"(catalog.junit.platform.launcher)
    }

    extensions.configure<com.diffplug.gradle.spotless.SpotlessExtension> {
        java {
            target("src/**/*.java")
            palantirJavaFormat()
            removeUnusedImports()
        }
    }
}
