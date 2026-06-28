plugins {
    kotlin("jvm") version "2.2.0"
    application
}

group = "org.maha"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

application {
    mainClass.set("org.maha.tempo.MainKt")
}

tasks.test {
    useJUnitPlatform()
}
