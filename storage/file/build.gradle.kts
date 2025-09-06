dependencies {
    // project
    implementation(project(":common:util"))
    implementation(project(":common:response"))

    // spring dependencies
    implementation("org.springframework.boot:spring-boot-starter-web")

    // aws
    implementation("software.amazon.awssdk:s3:${property("awsSdkVersion")}")

    testImplementation(kotlin("test"))
}