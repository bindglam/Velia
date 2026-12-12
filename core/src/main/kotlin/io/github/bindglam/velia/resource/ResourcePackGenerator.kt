package io.github.bindglam.velia.resource

import java.net.JarURLConnection
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.TreeMap
import java.util.jar.JarFile
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ResourcePackGenerator {

    private const val PACK_RESOURCE_DIR = "pack"
    private const val PACK_RESOURCE_PREFIX = "$PACK_RESOURCE_DIR/"

    data class GeneratedPack(
        val zipPath: Path,
        val sha1Hex: String,
        val entryCount: Int,
    )

    fun generateZip(registry: ResourceRegistry, outputZip: Path): GeneratedPack {
        val entries = TreeMap<String, ByteArray>()

        // 1-4a. Bundled pack.mcmeta, post-effects, core shaders, item definitions & models
        entries.putAll(loadBundledResources())

        // 5. User-registered TTF fonts
        for (font in registry.fonts()) {
            val ns = font.key().namespace()
            val value = font.key().value()
            val ttfPath = "assets/$ns/font/$value.ttf"
            if (Files.isRegularFile(font.sourcePath())) {
                entries[ttfPath] = Files.readAllBytes(font.sourcePath())
            }
            val fontJson = """{
  "providers": [
    {
      "type": "ttf",
      "file": "$ns:$value.ttf",
      "shift": [${font.shiftX()}, ${font.shiftY()}],
      "size": ${font.size()},
      "oversample": ${font.oversample()}
    }
  ]
}
"""
            putText(entries, "assets/$ns/font/$value.json", fontJson)
        }

        // 6. User-registered 3D/custom models
        for (model in registry.models()) {
            val ns = model.key().namespace()
            val value = model.key().value()
            if (Files.isRegularFile(model.modelJsonPath())) {
                entries["assets/$ns/models/item/$value.json"] = Files.readAllBytes(model.modelJsonPath())
            }
            val itemDef = """{
  "model": {
    "type": "minecraft:model",
    "model": "$ns:item/$value"
  }
}
"""
            putText(entries, "assets/$ns/items/$value.json", itemDef)
        }

        // 7. User-registered custom textures
        for (tex in registry.textures()) {
            val ns = tex.key().namespace()
            val value = tex.key().value()
            if (Files.isRegularFile(tex.imagePath())) {
                entries["assets/$ns/textures/$value.png"] = Files.readAllBytes(tex.imagePath())
            }
        }

        // Write deterministic ZIP
        outputZip.parent?.let { Files.createDirectories(it) }
        ZipOutputStream(Files.newOutputStream(outputZip)).use { zos ->
            for ((path, bytes) in entries) {
                val entry = ZipEntry(path)
                entry.time = 0L
                zos.putNextEntry(entry)
                zos.write(bytes)
                zos.closeEntry()
            }
        }

        val sha1Bytes = MessageDigest.getInstance("SHA-1").digest(Files.readAllBytes(outputZip))
        val sha1Hex = sha1Bytes.joinToString("") { "%02x".format(it) }
        return GeneratedPack(outputZip, sha1Hex, entries.size)
    }

    internal fun loadBundledResources(
        classLoader: ClassLoader = ResourcePackGenerator::class.java.classLoader,
    ): Map<String, ByteArray> {
        val urls = classLoader.getResources(PACK_RESOURCE_DIR)
        if (!urls.hasMoreElements()) {
            error("Bundled resource pack directory '$PACK_RESOURCE_DIR' not found on classpath")
        }

        val result = TreeMap<String, ByteArray>()
        for (url in urls.asSequence()) {
            when (url.protocol) {
                "file" -> loadFromDirectory(Path.of(url.toURI()), result)
                "jar" -> {
                    val connection = url.openConnection() as JarURLConnection
                    val jarPath = Path.of(connection.jarFileURL.toURI())
                    result.putAll(loadFromJar(jarPath, PACK_RESOURCE_PREFIX))
                }
                else -> error("Unsupported resource protocol '${url.protocol}' for bundled resource pack: $url")
            }
        }

        if (result.isEmpty()) {
            error("No bundled resource pack entries found under '$PACK_RESOURCE_DIR'")
        }
        return result
    }

    internal fun loadFromJar(
        jarPath: Path,
        prefix: String = PACK_RESOURCE_PREFIX,
    ): Map<String, ByteArray> {
        val result = TreeMap<String, ByteArray>()
        JarFile(jarPath.toFile()).use { jar ->
            val jarEntries = jar.entries()
            while (jarEntries.hasMoreElements()) {
                val entry = jarEntries.nextElement()
                if (entry.isDirectory) continue
                val name = entry.name
                if (!name.startsWith(prefix)) continue
                val relativePath = name.removePrefix(prefix)
                if (relativePath.isNotEmpty() && !isHiddenOrMetadataPath(relativePath)) {
                    jar.getInputStream(entry).use { input ->
                        result[relativePath] = input.readBytes()
                    }
                }
            }
        }
        return result
    }

    private fun loadFromDirectory(root: Path, out: MutableMap<String, ByteArray>) {
        Files.walk(root).use { stream ->
            stream
                .filter { Files.isRegularFile(it) }
                .forEach { file ->
                    val relativePath = root.relativize(file).toString().replace('\\', '/')
                    if (relativePath.isNotEmpty() && !isHiddenOrMetadataPath(relativePath)) {
                        out[relativePath] = Files.readAllBytes(file)
                    }
                }
        }
    }

    private fun isHiddenOrMetadataPath(relativePath: String): Boolean {
        return relativePath.split('/').any { it.startsWith(".") }
    }

    private fun putText(entries: MutableMap<String, ByteArray>, path: String, content: String) {
        entries[path] = content.toByteArray(StandardCharsets.UTF_8)
    }
}
