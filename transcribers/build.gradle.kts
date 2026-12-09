import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

subprojects {
    apply(plugin = "java")
    apply(plugin = "org.jetbrains.kotlin.jvm")

    dependencies {
        "implementation"(project(":api"))
    }

    project.extensions.configure<JavaPluginExtension>("java") {
        withSourcesJar()
        withJavadocJar()

        val java = JavaVersion.toVersion(17)
        targetCompatibility = java
        sourceCompatibility = java
    }

    project.extensions.configure<KotlinJvmProjectExtension>("kotlin") {
        jvmToolchain(17)
        compilerOptions {
            freeCompilerArgs.add("-Xexplicit-backing-fields") // idk it was yelling at me otherwise
            freeCompilerArgs.add("-Xcompanion-blocks-and-extensions")
        }
    }

    tasks {
        getByName<ProcessResources>("processResources") {
            properties(listOf("unitytranslate.plugin.json"), "version" to project.version)
        }
    }
}
