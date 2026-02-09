plugins {
    id("java")
    id("application")
    id("io.micronaut.application") version "4.2.1"
    id("io.freefair.lombok") version "9.1.0"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

version = "0.1"
group = "com.distribuida"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

repositories {
    mavenCentral()
}

dependencies {
    // BOM Micronaut 4
    implementation(platform("io.micronaut.platform:micronaut-platform:4.10.3"))

    // Core Micronaut
    annotationProcessor("io.micronaut:micronaut-http-validation")
    annotationProcessor("io.micronaut.data:micronaut-data-processor")
    implementation("io.micronaut:micronaut-runtime")
    implementation("io.micronaut:micronaut-http-client")
    implementation("io.micronaut.validation:micronaut-validation")

    // Data + JPA + Hikari
    implementation("io.micronaut.data:micronaut-data-hibernate-jpa")
    implementation("io.micronaut.sql:micronaut-jdbc-hikari")

    // PostgreSQL driver
    implementation("org.postgresql:postgresql:42.6.0")

    // YAML
    implementation("org.yaml:snakeyaml")

    // Discovery / Consul
    implementation("io.micronaut.discovery:micronaut-discovery-client")

    // Management / Actuator
    implementation("io.micronaut:micronaut-management")

    // Lombok
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    implementation("org.slf4j:slf4j-simple:2.0.9")

    // JSON (Micronaut Jackson)
    implementation("io.micronaut:micronaut-jackson-databind")

    runtimeOnly("com.fasterxml.jackson.core:jackson-databind")
}

application {
    mainClass.set("com.distribuida.Application")
}

micronaut {
    runtime("netty")
    testRuntime("junit5")
    processing {
        incremental(true)
        annotations("com.distribuida.*")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
    archiveBaseName.set("app-customers")
    archiveClassifier.set("")
    archiveVersion.set("0.0.1-SNAPSHOT")
    manifest {
        attributes["Main-Class"] = "com.distribuida.Application"
    }
}


