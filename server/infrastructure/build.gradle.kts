import org.flywaydb.core.Flyway
import org.jooq.codegen.gradle.CodegenTask
import org.testcontainers.postgresql.PostgreSQLContainer

buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath(libs.testcontainers.postgresql.plain)
        classpath(libs.flyway.postgresql)
        classpath(libs.postgresql)
    }
}

plugins {
    `java-test-fixtures`
    alias(libs.plugins.jooq.codegen)
}

dependencies {
    api(project(":shared:api"))
    implementation(project(":server:application"))
    implementation(libs.jooq)
    implementation(libs.hikari)
    implementation(libs.flyway.core)
    implementation(libs.flyway.postgresql)
    implementation(libs.postgresql)
    implementation(libs.itextpdf)
    jooqCodegen(libs.postgresql)

    testFixturesApi(platform(libs.testcontainers.bom))
    testFixturesApi(libs.testcontainers.postgresql)
    testFixturesApi(libs.jooq)
    testFixturesApi(platform(libs.junit.bom))
    testFixturesApi(libs.junit.jupiter)
    testFixturesImplementation(libs.hikari)
    testFixturesImplementation(project(":server:application"))

    testImplementation(testFixtures(project(":server:domain")))
    testImplementation(libs.archunit)
}

val migrations = layout.projectDirectory.dir("src/main/resources/db/migration")
var codegenDatabase: PostgreSQLContainer? = null

jooq {
    configuration {
        generator {
            name = "org.jooq.codegen.JavaGenerator"
            database {
                name = "org.jooq.meta.postgres.PostgresDatabase"
                inputSchema = "public"
                excludes = "flyway_schema_history"
            }
            target {
                packageName = "br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq"
            }
        }
    }
}

val codegenJdbcProperties = listOf("url", "user", "password").map { "jooq.codegen.jdbc.$it" }

val stopCodegenDatabase = tasks.register("stopCodegenDatabase") {
    doLast {
        codegenJdbcProperties.forEach(System::clearProperty)
        codegenDatabase?.stop()
    }
}

tasks.named<CodegenTask>("jooqCodegen") {
    inputs.dir(migrations)
    doFirst {
        val database = PostgreSQLContainer("postgres:16-alpine").apply { start() }
        codegenDatabase = database
        Flyway.configure(Flyway::class.java.classLoader)
            .dataSource(database.jdbcUrl, database.username, database.password)
            .locations("filesystem:${migrations.asFile}")
            .load()
            .migrate()
        codegenJdbcProperties.zip(listOf(database.jdbcUrl, database.username, database.password))
            .forEach { (key, value) -> System.setProperty(key, value) }
    }
    finalizedBy(stopCodegenDatabase)
}

sourceSets.named("main") { java.srcDir(tasks.named("jooqCodegen")) }

tasks.withType<Test> {
    systemProperty("org.jooq.no-logo", "true")
    systemProperty("org.jooq.no-tips", "true")
}
