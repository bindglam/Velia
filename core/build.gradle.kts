import xyz.jpenilla.resourcefactory.paper.PaperPluginYaml

plugins {
    id("paper-conventions")
    id("java-test-fixtures")
    alias(libs.plugins.resourceFactory.paper)
}

dependencies {
    implementation(project(":api"))
    testFixturesApi(project(":api"))
    testFixturesCompileOnly("io.papermc.paper:paper-api:${property("minecraft_version")}.build.+")

    compileOnly("com.github.retrooper:packetevents-spigot:2.15.0")
    testImplementation("com.github.retrooper:packetevents-spigot:2.15.0")
    testRuntimeOnly("io.netty:netty-all:4.1.72.Final")
}

paperPluginYaml {
    name = rootProject.name
    version = rootProject.version.toString()
    main = "$group.VeliaPlugin"
    loader = "$group.VeliaPluginLoader"
    apiVersion = "26.1"
    author = "bindglam"
    foliaSupported = true
    dependencies {
        server(name = "packetevents", load = PaperPluginYaml.Load.BEFORE, required = true, joinClasspath = true)
    }
}