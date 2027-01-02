val dslIndependentModulePathSet = setOf(
    rootProject.projects.documentifyProject.documentifyGradlePlugin.path,
    rootProject.projects.documentifyProject.documentifyOpenapiModel.path,
    rootProject.projects.documentifyProject.documentifyOpenapiRestdocs.path
)

subprojects {
    with(pluginManager) {
        apply(rootProject.libs.plugins.gradle.mavenCentral.publish.get().pluginId)
    }
    if (project.path in dslIndependentModulePathSet) return@subprojects
    dependencies {
        compileOnly(rootProject.libs.spring.boot.starter.test)
        if (project.path != rootProject.projects.documentifyProject.documentifyCore.path) {
            api(rootProject.projects.documentifyProject.documentifyCore)
        }
    }
}
