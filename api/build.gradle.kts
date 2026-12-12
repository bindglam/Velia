plugins {
    id("paper-conventions")
}

tasks.javadoc {
    options {
        encoding = Charsets.UTF_8.name()
        val standard = this as org.gradle.external.javadoc.StandardJavadocDocletOptions
        standard.charSet = Charsets.UTF_8.name()
        standard.docEncoding = Charsets.UTF_8.name()
    }
}
