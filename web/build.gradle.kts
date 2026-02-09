plugins {
    id("org.springframework.boot") version "3.2.1"
    id("io.spring.dependency-management") version "1.1.3"
    id("com.vaadin") version "24.2.7"
    java
}

group = "com.prog.distribuida"
version = "1.0-SNAPSHOT"
java.sourceCompatibility = JavaVersion.VERSION_21

repositories {
    mavenCentral()
}

dependencies {
    // Vaadin + Spring Boot
    implementation("com.vaadin:vaadin-spring-boot-starter:24.2.7")

    // Spring MVC (para Vaadin) + RestTemplate
    implementation("org.springframework.boot:spring-boot-starter-web")

 }

tasks.test {
    useJUnitPlatform()
}
vaadin {
    productionMode = true
}