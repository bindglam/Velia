package io.github.bindglam.velia.resource

import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.TreeMap
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ResourcePackGenerator {

    data class GeneratedPack(
        val zipPath: Path,
        val sha1Hex: String,
        val entryCount: Int,
    )

    fun generateZip(registry: ResourceRegistry, outputZip: Path): GeneratedPack {
        val entries = TreeMap<String, ByteArray>()

        // 1. pack.mcmeta
        putText(entries, "pack.mcmeta", ShaderSources.PACK_MCMETA)

        // 2. Post-effect blur + vignette (MC 26.4)
        putText(entries, "assets/velia/post_effect/backdrop_blur.json", ShaderSources.POST_EFFECT_BACKDROP_BLUR_JSON)
        putText(entries, "assets/velia/shaders/post/velia_blur_vignette.fsh", ShaderSources.POST_VELIA_BLUR_VIGNETTE_FSH)

        // 3. Core shaders & GLSL include (MC 26.4 std140 UBOs + item ortho/SDF/outline + consolidated text shader)
        putText(entries, "assets/minecraft/shaders/include/velia_common.glsl", ShaderSources.VELIA_COMMON_GLSL)
        putText(entries, "assets/minecraft/shaders/core/item.vsh", ShaderSources.ITEM_VSH)
        putText(entries, "assets/minecraft/shaders/core/item.fsh", ShaderSources.ITEM_FSH)
        putText(entries, "assets/minecraft/shaders/core/text.vsh", ShaderSources.TEXT_VSH)
        putText(entries, "assets/minecraft/shaders/core/text.fsh", ShaderSources.TEXT_FSH)

        // 4. Built-in Velia item definitions, models, and generated PNG textures
        putText(entries, "assets/velia/items/ui/carrier.json", ShaderSources.ITEM_DEF_CARRIER_JSON)
        putText(entries, "assets/velia/models/item/ui/carrier.json", ShaderSources.MODEL_CARRIER_JSON)

        putText(entries, "assets/velia/items/ui/sdf_quad.json", ShaderSources.ITEM_DEF_SDF_QUAD_JSON)
        putText(entries, "assets/velia/models/item/ui/sdf_quad.json", ShaderSources.MODEL_SDF_QUAD_JSON)
        entries["assets/velia/textures/item/ui/sdf_quad.png"] = PngGenerator.generateSdfQuadTexture()

        putText(entries, "assets/velia/items/ui/sdf_quad_bordered.json", ShaderSources.ITEM_DEF_SDF_QUAD_BORDERED_JSON)
        putText(entries, "assets/velia/models/item/ui/sdf_quad_bordered.json", ShaderSources.MODEL_SDF_QUAD_BORDERED_JSON)
        entries["assets/velia/textures/item/ui/sdf_border.png"] = PngGenerator.generateSdfBorderTexture()

        putText(entries, "assets/velia/items/ui/sdf_glow.json", ShaderSources.ITEM_DEF_SDF_GLOW_JSON)
        putText(entries, "assets/velia/models/item/ui/sdf_glow.json", ShaderSources.MODEL_SDF_GLOW_JSON)
        entries["assets/velia/textures/item/ui/sdf_glow.png"] = PngGenerator.generateSdfGlowTexture()

        putText(entries, "assets/velia/items/cursor/default.json", ShaderSources.ITEM_DEF_CURSOR_JSON)
        putText(entries, "assets/velia/models/item/cursor/default.json", ShaderSources.MODEL_CURSOR_JSON)
        entries["assets/velia/textures/item/cursor/default.png"] = PngGenerator.generateCursorTexture()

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

    private fun putText(entries: MutableMap<String, ByteArray>, path: String, content: String) {
        entries[path] = content.toByteArray(StandardCharsets.UTF_8)
    }
}
