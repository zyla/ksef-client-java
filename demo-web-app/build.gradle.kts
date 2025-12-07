plugins {
    java
    idea
    war
    id("org.springframework.boot") version "2.7.18"
    id("io.spring.dependency-management") version "1.1.5"
}

group = "pl.akmf.ksef"
version = "3.0.7"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
    create("integrationTestImplementation") {
        extendsFrom(configurations["testImplementation"])
    }
    create("integrationTestRuntimeOnly") {
        extendsFrom(configurations["testRuntimeOnly"])
    }
    create("integrationTestCompileOnly")
    create("integrationTestAnnotationProcessor")
}

repositories {
    mavenCentral()
}

val integrationTestImplementation by configurations
val jaxbVersion = "2.3.1"
val javaxValidationVersion = "2.0.1.Final"
val javaxAnnotationVersion = "1.3.2"
val commonsCollectionsVersion = "4.5.0"
val commonsLangsVersion = "3.18.0"
val jsr310Version = "2.17.1"
val wiremockStandaloneVersion = "2.35.0"
val testcontainersVersion = "1.21.3"
val awaitilityVersion = "4.2.0"
val googleZxing = "3.5.3"
val reflectionsVersion = "0.10.2"
val lombokVersion = "1.18.30"

dependencies {
    implementation(project(":ksef-client"))

    implementation("javax.xml.bind:jaxb-api:$jaxbVersion")
    implementation("com.sun.xml.bind:jaxb-impl:$jaxbVersion")
    // Validation
    implementation("javax.validation:validation-api:$javaxValidationVersion")
    implementation("javax.annotation:javax.annotation-api:$javaxAnnotationVersion")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:$jsr310Version")

    //
    implementation("org.apache.commons:commons-lang3:$commonsLangsVersion")
    implementation("org.apache.commons:commons-collections4:$commonsCollectionsVersion")

    //qr code
    implementation("com.google.zxing:core:$googleZxing")
    implementation("com.google.zxing:javase:$googleZxing")

    implementation("org.springframework.retry:spring-retry")
    implementation("org.springframework.boot:spring-boot-starter-web")
    compileOnly("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.projectlombok:lombok:$lombokVersion")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.testcontainers:junit-jupiter:${testcontainersVersion}")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // spring-boot-testcontainers is only available in Spring Boot 3.1+, use plain testcontainers
    integrationTestImplementation("org.testcontainers:junit-jupiter:${testcontainersVersion}")
    integrationTestImplementation("org.testcontainers:testcontainers:${testcontainersVersion}")
    integrationTestImplementation("com.github.tomakehurst:wiremock-jre8-standalone:${wiremockStandaloneVersion}")

    // Lombok for integration tests
    add("integrationTestAnnotationProcessor", "org.projectlombok:lombok:$lombokVersion")
    add("integrationTestCompileOnly", "org.projectlombok:lombok:$lombokVersion")
    implementation("org.awaitility:awaitility:${awaitilityVersion}")

    testImplementation("org.reflections:reflections:${reflectionsVersion}")
}

sourceSets {
    create("integrationTest") {
        java.setSrcDirs(listOf("src/integrationTest/java"))
        resources.setSrcDirs(listOf("src/integrationTest/resources"))
        compileClasspath += sourceSets["main"].output
        runtimeClasspath += sourceSets["main"].output
    }
}

tasks.register<Test>("unitTest") {
    description = "Runs unit tests."
    group = "Verification"
    useJUnitPlatform()
}

tasks.register<Test>("integrationTest") {
    description = "Runs integration tests."
    group = "Verification"
    testClassesDirs = sourceSets["integrationTest"].output.classesDirs
    classpath = sourceSets["integrationTest"].runtimeClasspath
    useJUnitPlatform()
    testLogging {
        events("failed")
        setExceptionFormat("full")
    }
}

tasks.named("check") {
    dependsOn(tasks.named("integrationTest"), tasks.named("unitTest"))
}

tasks.withType<Test> {
    useJUnitPlatform()
}
