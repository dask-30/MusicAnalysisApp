plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
    id ("com.diffplug.spotless") version "8.8.0"
}

group = "org.example"
version = "0.0.1-SNAPSHOT"
description = "backend"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // Web: REST controllers and embedded server
    implementation("org.springframework.boot:spring-boot-starter-web")

    // Database: JPA/Hibernate, connection pool (HikariCP) and transactions
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")

    //Validation
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Security and BCrypt
    implementation ("org.springframework.security:spring-security-crypto")
    implementation ("org.springframework.boot:spring-boot-starter-security")

    // PostgreSQL: JDBC driver, only needed at runtime
    runtimeOnly("org.postgresql:postgresql")

    // Lombok: generates boilerplate code at compile time
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testCompileOnly("org.projectlombok:lombok")
    testAnnotationProcessor("org.projectlombok:lombok")

    // Testing: JUnit, Mockito, AssertJ and Spring test support
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    //Mapstruct
    implementation ("org.mapstruct:mapstruct:1.6.3")
    annotationProcessor ("org.mapstruct:mapstruct-processor:1.6.3")

    //JWT
    implementation("io.jsonwebtoken:jjwt-api:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")

}

spotless {
    java {
        palantirJavaFormat()
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
