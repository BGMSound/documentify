dependencies {
    api(projects.documentifyProject.documentifyOpenapiModel)
    compileOnly(platform(libs.spring.boot.dependencies))
    compileOnly(libs.spring.web)
    compileOnly(libs.spring.restdocs.core)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(platform(libs.spring.boot.dependencies))
    testImplementation(libs.spring.web)
    testImplementation(libs.spring.restdocs.core)
}
