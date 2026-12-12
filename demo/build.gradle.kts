import xyz.jpenilla.resourcefactory.paper.PaperPluginYaml

plugins {
    id("paper-conventions")
    alias(libs.plugins.resourceFactory.paper)
    alias(libs.plugins.shadow)
}

dependencies {
    compileOnly(project(":api"))
    implementation(project(":dsl"))
    testImplementation(project(":api"))
    testImplementation(project(":core"))
    testImplementation(testFixtures(project(":core")))
}

val groupString = group.toString()

tasks {
    jar {
        finalizedBy(shadowJar)
    }

    shadowJar {
        archiveClassifier = ""

        dependencies {
            exclude(dependency("org.jetbrains:annotations"))
        }

        relocate("kotlin", "$groupString.demo.shaded.kotlin")
    }
}

paperPluginYaml {
    name = "${rootProject.name}-Demo"
    version = rootProject.version.toString()
    main = "$group.VeliaDemoPlugin"
    apiVersion = "26.1"
    author = "bindglam"
    foliaSupported = true
    dependencies {
        server(name = "Velia", load = PaperPluginYaml.Load.BEFORE, required = true, joinClasspath = true)
    }
}
