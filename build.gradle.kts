plugins {
    java
    application
}

application {
    mainClass.set("br.com.fortunaboard.FortunaBoardApplication")
}

group = "br.com.fortunaboard"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}


dependencies {
    // Dependência principal para testes com JUnit 5
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")

    // Launcher necessário para executar os testes no Gradle
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.12.2")
}


java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.test {
    useJUnitPlatform()
}
