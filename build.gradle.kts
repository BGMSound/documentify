import com.vanniktech.maven.publish.MavenPublishBaseExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import java.time.Year

plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.plugin.spring) apply false
    alias(libs.plugins.gradle.mavenCentral.publish) apply false
    alias(libs.plugins.kotlinx.kover)
    java
    signing
    `maven-publish`
}

group = extra["project.group"] as String
version = extra["project.version.id"] as String

val publicModulePathSet = setOf(
    rootProject.projects.documentifyProject.documentifyCore.path,
    rootProject.projects.documentifyProject.documentifyGradlePlugin.path,
    rootProject.projects.documentifyProject.documentifyMvc.path,
    rootProject.projects.documentifyProject.documentifyOpenapiModel.path,
    rootProject.projects.documentifyProject.documentifyOpenapiRestdocs.path,
    rootProject.projects.documentifyProject.documentifyReactive.path,
    rootProject.projects.documentifyStarters.documentifyStarterMvc.path,
    rootProject.projects.documentifyStarters.documentifyStarterReactive.path
)

repositories {
    mavenCentral()
}

subprojects {
    group = rootProject.group
    version = rootProject.version
    with(pluginManager) {
        apply(rootProject.libs.plugins.kotlin.jvm.get().pluginId)
        apply(rootProject.libs.plugins.kotlin.plugin.spring.get().pluginId)
    }
    repositories {
        mavenCentral()
    }
    dependencies {
        "testRuntimeOnly"(rootProject.libs.junit.platform.launcher)
    }
    tasks {
        java {
            sourceCompatibility = JavaVersion.VERSION_21
            targetCompatibility = JavaVersion.VERSION_21
        }
        withType<KotlinCompile> {
            compilerOptions {
                freeCompilerArgs.add("-Xjsr305=strict")
                jvmTarget.set(JvmTarget.JVM_21)
            }
        }
        test {
            useJUnitPlatform()
        }
    }
    if (publicModulePathSet.contains(project.path)) {
        with(pluginManager) {
            apply(rootProject.libs.plugins.gradle.mavenCentral.publish.get().pluginId)
            apply(plugin = "signing")
            apply(plugin = "maven-publish")
        }
        configure<SigningExtension> {
            val gpgSecret = project.findProperty("gpg.secret").toString()
            val gpgPassphrase = project.findProperty("gpg.passphrase").toString()

            useInMemoryPgpKeys(gpgSecret, gpgPassphrase)
            sign(publishing.publications)
        }
        configure<MavenPublishBaseExtension> {
            publishToMavenCentral(automaticRelease = true)

            val projectGroup = property("project.group").toString()
            val projectArtifactId = name.replace("-gradle-plugin", ".gradle.plugin")
            val projectName = property("project.name").toString()
            val projectVersion = property("project.version.id").toString()
            val projectDescription = property("project.description").toString()
            val projectUrl = property("project.url").toString()
            val projectUrlScm = property("project.url.scm").toString()
            val projectLicense = property("project.license").toString()
            val projectLicenseUrl = property("project.license.url").toString()
            val projectDeveloperId = property("project.developer.id").toString()
            val projectDeveloperName = property("project.developer.name").toString()
            val projectDeveloperEmail = property("project.developer.email").toString()
            val projectDeveloperUrl = property("project.developer.url").toString()

            coordinates(
                groupId = projectGroup,
                artifactId = projectArtifactId,
                version = projectVersion
            )

            pom {
                name = projectName
                description = projectDescription
                inceptionYear = "${Year.now().value}"
                url = projectUrl
                licenses {
                    license {
                        name = projectLicense
                        url = projectLicenseUrl
                        distribution = projectUrl
                    }
                }
                developers {
                    developer {
                        id = projectDeveloperId
                        name = projectDeveloperName
                        email = projectDeveloperEmail
                        url = projectDeveloperUrl
                    }
                }
                scm {
                    url = projectUrlScm
                    connection = "scm:git:git://github.com/${projectDeveloperId}"
                    developerConnection = "scm:git:ssh://git@github.com/${projectDeveloperId}"
                }
            }
        }
    }
}

kover {
    merge {
        projects(
            rootProject.projects.documentifyProject.documentifyCore.path,
            rootProject.projects.documentifyProject.documentifyMvc.path,
            rootProject.projects.documentifyProject.documentifyOpenapiModel.path,
            rootProject.projects.documentifyProject.documentifyOpenapiRestdocs.path,
            rootProject.projects.documentifyProject.documentifyReactive.path,
            rootProject.projects.documentifySample.mvcSample.path,
            rootProject.projects.documentifySample.reactiveSample.path
        )
    }
    reports {
        filters {
            excludes.classes.add("**.sample.**")
        }
    }
}
