plugins {
    application
}

application {
    applicationName = "avicena"
    mainClass.set("br.udesc.ceavi.progii.avicena.app.desktop.Main")
}

dependencies {
    implementation(project(":app:shared"))
    implementation(project(":server:infrastructure"))
    implementation(libs.flatlaf)

    testImplementation(testFixtures(project(":server:infrastructure")))
    testImplementation(libs.archunit)
}

tasks.named<JavaExec>("run") {
    workingDir = rootDir
}

tasks.withType<Test> {
    systemProperty("java.awt.headless", "true")
}
