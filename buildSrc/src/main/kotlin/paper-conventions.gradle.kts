plugins {
    id("standard-conventions")
}

val minecraftVersion = property("minecraft_version").toString()
dependencies {
    compileOnly("io.papermc.paper:paper-api:$minecraftVersion.build.+")
    testImplementation("io.papermc.paper:paper-api:${property("minecraft_version")}.build.+")
}