dependencies {
    // project
    implementation(project(":domain"))
    implementation(project(":common:constant"))
    implementation(project(":common:util"))
    implementation(project(":common:response"))
    implementation(project(":storage:rdb"))
    implementation(project(":storage:file"))

    // spring dependencies
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // api docs
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:${property("apiDocsVersion")}")

    // aws
    implementation("software.amazon.awssdk:s3:${property("awsSdkVersion")}")

    // querydsl
    implementation("com.querydsl:querydsl-jpa:${property("queryDslVersion")}:jakarta")

    // test dependencies
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation("org.springframework.boot:spring-boot-starter-test") {
        exclude(group = "org.mockito", module = "mockito-core")
    }
    testImplementation("io.mockk:mockk:1.13.12")
    testImplementation("com.ninja-squad:springmockk:4.0.2") // @MockkBean 지원
    testImplementation("org.assertj:assertj-core:3.25.3")
    // (선택) Testcontainers Localstack 사용 시
    testImplementation("org.testcontainers:junit-jupiter:1.20.1")
    testImplementation("org.testcontainers:localstack:1.20.1")

}

springBoot {
    mainClass.set("io.purple.wine.api.AppApplicationKt")
}

tasks.getByName("bootJar") {
    enabled = true
}

tasks.getByName("jar") {
    enabled = false
}
