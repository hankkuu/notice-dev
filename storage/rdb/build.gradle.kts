dependencies {
    // project
    implementation(project(":domain"))
    implementation(project(":common:constant"))
    implementation(project(":common:response"))

    // spring dependencies
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")

    // querydsl
    implementation("com.querydsl:querydsl-jpa:${property("queryDslVersion")}:jakarta")

    // database
    runtimeOnly("com.h2database:h2:2.3.232")
    //runtimeOnly("com.mysql:mysql-connector-j")

    testImplementation(kotlin("test"))
}