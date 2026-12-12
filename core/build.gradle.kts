plugins {
    id("paper-conventions")
    alias(libs.plugins.resourceFactory.paper)
}

dependencies {
    implementation(project(":api"))
    testImplementation("io.papermc.paper:paper-api:${property("minecraft_version")}.build.+")
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks {
    processResources {
        exclude("**/.DS_Store")
    }
    test {
        useJUnitPlatform()
    }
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
    }
}