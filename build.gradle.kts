plugins {
    id("org.springframework.boot") version "3.3.5"
    id("io.spring.dependency-management") version "1.1.6"
    java
}

group = "pilot"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:2023.0.1")
    }
}

dependencies {
    // 웹, JSON, Validation
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Feign Client
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")

    // JPA
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")

    // Lombok
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    // MySQL
    runtimeOnly("com.mysql:mysql-connector-j")

    // Redis
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("org.lz4:lz4-java:1.8.0")

    // Swagger (Spring Boot 3.x 호환)
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.6.0")

    // 개발 전용 도구
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    // 구성 프로세서
    testImplementation("org.springframework.boot:spring-boot-starter-test") {
        exclude(group = "org.mockito") // 스프링 부트 기본 mockito 제거
    }
    // 테스트
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    // 최신 Mockito & ByteBuddy
    // JUnit 5용 Mockito Extension 포함
    testImplementation("org.mockito:mockito-junit-jupiter:5.14.0")
    // ByteBuddy 최신 버전
    testImplementation("net.bytebuddy:byte-buddy:1.15.7")
    testImplementation("net.bytebuddy:byte-buddy-agent:1.15.7")
}

tasks.test {
    useJUnitPlatform()
    jvmArgs("--add-opens", "java.base/java.lang=ALL-UNNAMED")
    jvmArgs("-XX:+EnableDynamicAgentLoading")
}
