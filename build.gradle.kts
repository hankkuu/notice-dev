import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

/**
 * description
 * 루트 프로젝트에 대한 설정을 적용합니다.
 * 루트 프로젝트는 모든 하위 모듈에 대한 설정을 상속합니다.
 * apply false: 플러그인은 필요할 때 하위 모듈에서 적용될 수 있도록 설정.
 * 루트에서는 공통적으로 사용할 플러그인의 버전 관리만 설정하고 실제 적용은 각 모듈에서 하도록 유연성을 제공합니다.
 */
plugins {
    kotlin("jvm")
    kotlin("plugin.spring") apply false
    kotlin("plugin.jpa") apply false
    id("org.springframework.boot") apply false
    id("io.spring.dependency-management")
}

/**
 * description
 * 모든 프로젝트(루트 프로젝트 및 서브 모듈)에 대해 공통된 설정을 적용합니다.
 * 프로젝트에서 의존성을 다운로드할 리포지토리를 설정합니다.
 * mavenCentral()을 사용해 Maven Central Repository 에서 의존성을 가져옵니다.
 */
allprojects {
    group = "${property("projectGroup")}"
    version = "${property("applicationVersion")}"

    repositories {
        mavenCentral()
        maven(url = "https://repo.spring.io/milestone")
    }
}

/**
 * description
 * 하위 모듈들에 공통된 설정을 적용합니다.
 * 하위 모듈은 각각 subprojects 블록 내에서 정의된 플러그인 및 설정을 상속받습니다.
 */
subprojects {
    apply(plugin = "org.springframework.boot")
    apply(plugin = "io.spring.dependency-management")
    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "org.jetbrains.kotlin.plugin.spring")
    apply(plugin = "org.jetbrains.kotlin.plugin.jpa")

    dependencies {
        implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
        implementation("org.jetbrains.kotlin:kotlin-reflect")

        //annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

        testImplementation("org.springframework.boot:spring-boot-starter-test")
//        testImplementation("io.projectreactor:reactor-test")
//        testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
//        testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")

        testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    }

    /**
     * description
     * compileOnly 에 대한 설정을 하고 있습니다.
     * 이는 annotationProcessor 설정이 compileOnly 와 함께 확장된다는 의미입니다.
     * 컴파일 시점에만 필요한 의존성(예: 설정 파일)을 설정하는 데 사용됩니다.
     */
    configurations {
        compileOnly {
            extendsFrom(configurations.annotationProcessor.get())
        }
    }

    /**
     * description
     * 빌드 성능을 최적화하기 위해 필요한 경우 멀티 모듈 프로젝트에서는 일부 모듈의 작업을 비활성화하거나 빌드 캐시를 사용합니다.
     * 라이브러리 모듈에서는 Spring Boot 의 bootJar 비활성화
     * 일반 모듈에서는 JAR 파일 빌드 활성화
     */
    tasks.getByName("bootJar") {
        enabled = false
    }

    tasks.getByName("jar") {
        enabled = true
    }

    /**
     * description
     * Java 및 Kotlin 컴파일러 설정을 통일합니다.
     * Java 및 Kotlin 컴파일러의 소스 및 대상 호환성을 프로젝트의 Java 버전으로 설정합니다.
     * 테스트 작업은 JUnit 플랫폼을 사용하도록 설정합니다.
     */
    val javaVersion: String by project
    tasks.withType<JavaCompile> {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }

    tasks.withType<KotlinCompile> {
        kotlinOptions {
            freeCompilerArgs = listOf("-Xjsr305=strict")
            jvmTarget = javaVersion
        }
    }

    /**
     * description
     * https://docs.gradle.org/current/javadoc/org/gradle/api/tasks/testing/logging/TestLogEvent.html
     * https://docs.gradle.org/current/dsl/org.gradle.api.tasks.testing.logging.TestLogging.html?ref=blog.hkwon.me
     */
    tasks.withType<Test> {
        useJUnitPlatform()
        testLogging {
            events("passed", "skipped", "failed")
            showStandardStreams = true
            showCauses = true
            showExceptions = true
            showStackTraces = true
            exceptionFormat = TestExceptionFormat.FULL
        }
    }

}