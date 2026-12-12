package io.github.bindglam.velia.resource

import java.io.IOException
import java.net.JarURLConnection
import java.nio.charset.StandardCharsets
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.time.Instant
import java.util.TreeMap
import java.util.jar.JarFile
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ResourcePackGenerator {

    private const val PACK_RESOURCE_DIR = "pack"
    private const val PACK_RESOURCE_PREFIX = "$PACK_RESOURCE_DIR/"
    private const val TEXTURE_MODEL_TEMPLATE_PATH = "templates/texture_model.json"
    private const val TEXTURE_ITEM_TEMPLATE_PATH = "templates/texture_item.json"

    private val textureModelTemplate: String by lazy { loadTemplate(TEXTURE_MODEL_TEMPLATE_PATH) }
    private val textureItemTemplate: String by lazy { loadTemplate(TEXTURE_ITEM_TEMPLATE_PATH) }

    fun generateZip(registry: ResourceRegistry, outputZip: Path): ResourcePackInfo {
        val entries = TreeMap<String, ByteArray>()

        // 1-4. Bundled pack.mcmeta, post-effects, core shaders, item definitions, models & textures
        entries.putAll(loadBundledResources())

        // 5. User-registered custom textures (+ optional default flat quad item model)
        for (tex in registry.textures()) {
            val ns = tex.key().namespace()
            val value = tex.key().value()
            val texBytes = readAssetBytes("texture asset ${tex.key()}") { tex.source().readBytes() }
            entries["assets/$ns/textures/$value.png"] = texBytes

            if (tex.generateItemModel()) {
                putTextIfAbsent(
                    entries,
                    "assets/$ns/models/item/$value.json",
                    renderTemplate(textureModelTemplate, ns, value),
                )
                putTextIfAbsent(
                    entries,
                    "assets/$ns/items/$value.json",
                    renderTemplate(textureItemTemplate, ns, value),
                )
            }
        }

        // Write deterministic ZIP via sibling temp file and atomic replace
        outputZip.parent?.let { Files.createDirectories(it) }
        val tempZip = outputZip.resolveSibling("${outputZip.fileName}.tmp")
        try {
            ZipOutputStream(Files.newOutputStream(tempZip)).use { zos ->
                for ((path, bytes) in entries) {
                    val entry = ZipEntry(path)
                    entry.time = 0L
                    zos.putNextEntry(entry)
                    zos.write(bytes)
                    zos.closeEntry()
                }
            }

            val sha1Bytes = MessageDigest.getInstance("SHA-1").digest(Files.readAllBytes(tempZip))
            val sha1Hex = sha1Bytes.joinToString("") { "%02x".format(it) }

            try {
                Files.move(tempZip, outputZip, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(tempZip, outputZip, StandardCopyOption.REPLACE_EXISTING)
            }

            return ResourcePackInfo(outputZip, sha1Hex, entries.size, Instant.now())
        } finally {
            Files.deleteIfExists(tempZip)
        }
    }

    internal fun loadBundledResources(
        classLoader: ClassLoader = ResourcePackGenerator::class.java.classLoader,
    ): Map<String, ByteArray> {
        return scanClasspathResources(classLoader, PACK_RESOURCE_DIR)
    }

    private fun scanClasspathResources(
        classLoader: ClassLoader,
        resourceRoot: String,
    ): Map<String, ByteArray> {
        val normalizedRoot = resourceRoot.replace('\\', '/').trim('/')
        require(normalizedRoot.isNotEmpty()) { "resourceRoot must not be blank" }

        var urls = classLoader.getResources(normalizedRoot)
        if (!urls.hasMoreElements()) {
            urls = classLoader.getResources("$normalizedRoot/")
        }
        if (!urls.hasMoreElements()) {
            throw IllegalArgumentException("Classpath resource root '$normalizedRoot' not found")
        }

        val prefix = "$normalizedRoot/"
        val result = TreeMap<String, ByteArray>()
        for (url in urls.asSequence()) {
            when (url.protocol) {
                "file" -> loadFromDirectory(Path.of(url.toURI()), result)
                "jar" -> {
                    val connection = url.openConnection() as JarURLConnection
                    val jarPath = Path.of(connection.jarFileURL.toURI())
                    result.putAll(loadFromJar(jarPath, prefix))
                }
                else -> error("Unsupported resource protocol '${url.protocol}' for resource root: $url")
            }
        }

        if (result.isEmpty()) {
            throw IllegalArgumentException("No resource pack entries found under classpath root '$normalizedRoot'")
        }
        return result
    }

    private fun scanDirectory(root: Path): Map<String, Path> {
        require(Files.isDirectory(root)) { "Not a directory: $root" }
        val result = TreeMap<String, Path>()
        Files.walk(root).use { stream ->
            stream
                .filter { Files.isRegularFile(it) }
                .forEach { file ->
                    val relativePath = root.relativize(file).toString().replace('\\', '/')
                    if (relativePath.isNotEmpty() && !isHiddenOrMetadataPath(relativePath)) {
                        result[relativePath] = file
                    }
                }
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
        for ((relativePath, file) in scanDirectory(root)) {
            out[relativePath] = Files.readAllBytes(file)
        }
    }

    private fun isHiddenOrMetadataPath(relativePath: String): Boolean {
        return relativePath.split('/').any { it.startsWith(".") }
    }

    private inline fun readAssetBytes(label: String, reader: () -> ByteArray): ByteArray {
        try {
            return reader()
        } catch (e: IOException) {
            throw IllegalStateException("Failed to read $label", e)
        }
    }

    private fun loadTemplate(resourcePath: String): String {
        val stream = ResourcePackGenerator::class.java.classLoader.getResourceAsStream(resourcePath)
            ?: error("Bundled template resource '$resourcePath' not found on classpath")
        return stream.use { it.readBytes().toString(StandardCharsets.UTF_8) }
    }

    private fun renderTemplate(template: String, namespace: String, value: String): String {
        return template
            .replace("\${namespace}", namespace)
            .replace("\${value}", value)
    }

    private fun putTextIfAbsent(entries: MutableMap<String, ByteArray>, path: String, content: String) {
        entries.putIfAbsent(path, content.toByteArray(StandardCharsets.UTF_8))
    }
}
