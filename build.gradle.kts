import xyz.jpenilla.runpaper.task.RunServer

plugins {
    id("standard-conventions")
    alias(libs.plugins.runTask.paper)
    alias(libs.plugins.shadow)
}

dependencies {
    implementation(project(":core"))
}

val groupString = group.toString()
val versionString = version.toString()
val mcVersionString = property("minecraft_version").toString()
val supportedVersions = listOf(
    "26.4"
)

val runServerAction = Action<RunServer> {
    version(mcVersionString)

    downloadPlugins {
        pluginJars(project("demo").tasks.shadowJar.flatMap {
            it.archiveFile
        })
        modrinth("packetevents", "2.15.0+spigot")
        //modrinth("placeholderapi", "2.12.1")
        //github("SkriptLang", "Skript", "2.12.2", "Skript-2.12.2.jar")
        //github("SkriptLang", "skript-reflect", "v2.6.1", "skript-reflect-2.6.1.jar")
    }
}

runPaper.folia.registerTask(op = runServerAction)

tasks {
    runServer {
        runServerAction.execute(this)
    }

    jar {
        finalizedBy(shadowJar)
    }

    shadowJar {
        archiveClassifier = ""

        dependencies {
            exclude(dependency("org.jetbrains:annotations"))
        }

        fun prefix(pattern: String) {
            relocate(pattern, "$groupString.shaded.$pattern")
        }
        prefix("kotlin")
    }
}