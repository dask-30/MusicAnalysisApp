import org.openapitools.generator.gradle.plugin.tasks.GenerateTask

plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
    id("com.diffplug.spotless") version "8.8.0"
    id("org.springdoc.openapi-gradle-plugin") version "2.1.0"
    id("org.openapi.generator") version "7.20.0"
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
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    // Database: JPA/Hibernate, connection pool (HikariCP) and transactions
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")

    // Validation
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Security (includes BCrypt via spring-security-crypto)
    implementation("org.springframework.boot:spring-boot-starter-security")

    // PostgreSQL: JDBC driver, only needed at runtime
    runtimeOnly("org.postgresql:postgresql")

    // H2: used by the "openapi" profile during spec generation
    runtimeOnly("com.h2database:h2")

    // Lombok: generates boilerplate code at compile time
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testCompileOnly("org.projectlombok:lombok")
    testAnnotationProcessor("org.projectlombok:lombok")

    // MapStruct (the binding lets it see Lombok-generated accessors)
    implementation("org.mapstruct:mapstruct:1.6.3")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")
    annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")

    // JWT
    implementation("io.jsonwebtoken:jjwt-api:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")

    // OpenAPI: 3.3.x matches Spring Boot 4.2
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.3.1")

    //Flyway
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")

    //Testing
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

}

spotless {
    java {
        palantirJavaFormat()
    }
}

openApi {
    apiDocsUrl.set("http://localhost:8080/v3/api-docs")
    outputDir.set(layout.buildDirectory.dir("openapi"))
    outputFileName.set("openapi.json")
    waitTimeInSeconds.set(60)
    customBootRun {
        args.set(listOf("--spring.profiles.active=openapi"))
    }
}

tasks.register<GenerateTask>("generateAngularClient") {
    dependsOn(tasks.named("generateOpenApiDocs"))
    generatorName.set("typescript-angular")
    inputSpec.set(layout.buildDirectory.file("openapi/openapi.json").get().asFile.toURI().toString())
    outputDir.set(file("$projectDir/../frontend/src/api/generated").absolutePath)
    cleanupOutput.set(true) // wipes outputDir first: keep no handwritten files there
    apiPackage.set("api")
    modelPackage.set("model")
    configOptions.set(mapOf("ngVersion" to "22.3.0")) // set to your Angular version
}

tasks.withType<Test> {
    useJUnitPlatform()
}
