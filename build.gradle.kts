plugins {
    java
    application
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "com.tlbbgmtool"
version = "1.0.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

application {
    mainClass.set("com.tlbbgmtool.Main")
}

repositories {
    mavenCentral()
}

dependencies {
    // FlatLaf — modern flat Look & Feel for Swing
    implementation("com.formdev:flatlaf:3.4.1")
    implementation("com.formdev:flatlaf-extras:3.4.1")

    // MySQL Connector
    implementation("com.mysql:mysql-connector-j:8.4.0")

    // Test
    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "com.tlbbgmtool.Main"
    }
}

tasks.shadowJar {
    archiveClassifier.set("all")
    mergeServiceFiles()
}
