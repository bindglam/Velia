package io.github.bindglam.velia

import io.papermc.paper.plugin.loader.PluginClasspathBuilder
import io.papermc.paper.plugin.loader.PluginLoader
import io.papermc.paper.plugin.loader.library.ClassPathLibrary
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver
import org.eclipse.aether.repository.RemoteRepository

@Suppress("unstableApiUsage", "unused")
class VeliaPluginLoader : PluginLoader {
    override fun classloader(classpathBuilder: PluginClasspathBuilder) {
        classpathBuilder.addLibrary(mavenCentral())
        classpathBuilder.addLibrary(jitpack())
    }

    private fun mavenCentral(): ClassPathLibrary {
        val resolver = MavenLibraryResolver()

        resolver.addRepository(RemoteRepository.Builder("central", "default", "https://maven-central.storage-download.googleapis.com/maven2").build())

        return resolver
    }

    private fun jitpack(): ClassPathLibrary {
        val resolver = MavenLibraryResolver()

        resolver.addRepository(RemoteRepository.Builder("jitpack", "default", "https://jitpack.io").build())

        return resolver
    }
}