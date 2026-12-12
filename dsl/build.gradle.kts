plugins {
    id("paper-conventions")
}

dependencies {
    compileOnly(project(":api"))
    testImplementation(project(":api"))
    testImplementation(project(":core"))
    testImplementation(testFixtures(project(":core")))
}
