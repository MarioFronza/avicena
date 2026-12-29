plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "avicena"
include(":server:domain")
include(":server:application")
