package io.github.bindglam.velia.resource

import net.kyori.adventure.key.Key
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.atomic.AtomicInteger
import java.util.jar.JarEntry
import java.util.jar.JarOutputStream
import java.util.zip.ZipFile
import javax.imageio.ImageIO

class ResourcePackGeneratorTest {

    @Test
    fun `generates valid MC 26_4 resource pack zip with shaders textures and sha1`(@TempDir tempDir: Path) {
        val registry = VeliaResourceRegistry()

        val texFile = tempDir.resolve("badge.png")
        Files.write(texFile, byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47))
        registry.registerTexture(TextureAsset.of(Key.key("demo", "gui/badge"), texFile))

        val outZip = tempDir.resolve("velia-pack.zip")
        val generated = ResourcePackGenerator.generateZip(registry, outZip)

        assertTrue(Files.isRegularFile(generated.zipPath()))
        assertEquals(40, generated.sha1Hex().length)
        assertTrue(generated.sha1Hex().all { it in '0'..'9' || it in 'a'..'f' })

        ZipFile(outZip.toFile()).use { zip ->
            fun readText(entry: String): String {
                val ze = zip.getEntry(entry)
                assertNotNull(ze, "Missing zip entry: $entry")
                return zip.getInputStream(ze).readAllBytes().toString(StandardCharsets.UTF_8)
            }

            fun readBytes(entry: String): ByteArray {
                val ze = zip.getEntry(entry)
                assertNotNull(ze, "Missing zip entry: $entry")
                return zip.getInputStream(ze).readAllBytes()
            }

            val mcmeta = readText("pack.mcmeta")
            assertTrue(mcmeta.trim().startsWith("{"))
            assertTrue(mcmeta.trim().endsWith("}"))
            assertTrue(mcmeta.contains("\"pack_format\": 104"))
            assertTrue(mcmeta.contains("\"max_format\": [104, 0]"))

            val entryNames = zip.entries().asSequence().map { it.name }.toList()
            assertFalse(entryNames.any { it.startsWith("pack/") }, "ZIP entries must not have pack/ prefix")
            assertFalse(entryNames.any { it.endsWith(".DS_Store") }, "ZIP entries must not include .DS_Store")

            val postJson = readText("assets/velia/post_effect/backdrop_blur.json")
            assertTrue(postJson.contains("\"use_depth_buffer\": true"))
            assertTrue(postJson.contains("minecraft:core/screentriangle"))
            assertTrue(postJson.contains("velia:post/velia_blur_vignette"))

            val postFsh = readText("assets/velia/shaders/post/velia_blur_vignette.fsh")
            assertTrue(postFsh.contains("#version 330"))
            assertTrue(postFsh.contains("#extension GL_ARB_separate_shader_objects : require"))
            assertTrue(postFsh.contains("#include <minecraft:globals.glsl>"))
            assertTrue(postFsh.contains("uniform sampler2D InSampler;"))
            assertTrue(postFsh.contains("uniform sampler2D DepthSampler;"))
            assertTrue(postFsh.contains("velia_isForegroundUi"))
            assertTrue(postFsh.contains("depth > 0.978"))
            assertTrue(postFsh.contains("RENDERPEARL_DEPTH_IS_ZERO_TO_ONE"))
            assertTrue(postFsh.contains("layout(location = 0)"))

            val commonGlsl = readText("assets/minecraft/shaders/include/velia_common.glsl")
            assertTrue(!commonGlsl.contains("#version"))

            assertTrue(zip.getEntry("assets/minecraft/shaders/core/entity.vsh") == null, "entity.vsh override should not exist")
            assertTrue(zip.getEntry("assets/minecraft/shaders/core/entity.fsh") == null, "entity.fsh override should not exist")

            val itemVsh = readText("assets/minecraft/shaders/core/item.vsh")
            val itemFsh = readText("assets/minecraft/shaders/core/item.fsh")
            assertTrue(itemVsh.contains("#extension GL_ARB_separate_shader_objects : require"))
            assertTrue(itemVsh.contains("#include <minecraft:dynamictransforms.glsl>"))
            assertTrue(itemVsh.contains("#include <minecraft:projection.glsl>"))
            assertTrue(itemVsh.contains("Position.z < -2000.0"))
            assertTrue(itemVsh.contains("-4000.0"))
            assertTrue(itemVsh.contains("-8000.0"))
            assertTrue(itemVsh.contains("isVeliaOutline"))
            assertTrue(itemVsh.contains("veliaLightCode.x += 16"))
            assertTrue(itemVsh.contains("ProjMat[3][2] > 0.0"))
            assertTrue(itemVsh.contains("0.980 + uiPos.z * 0.0048"))
            assertTrue(itemVsh.contains("RENDERPEARL_DEPTH_IS_ZERO_TO_ONE"))
            assertTrue(itemVsh.contains("invAspect"))
            assertTrue(itemVsh.contains("sphericalVertexDistance = 0.0"))
            assertTrue(itemVsh.contains("gl_VertexIndex"))
            assertTrue(!itemVsh.contains("gl_VertexID"))
            assertTrue(itemVsh.contains("layout(location = 7) out vec2 veliaLocalUv;"))
            assertTrue(itemVsh.contains("layout(location = 8) flat out vec4 veliaRawColor;"))
            assertTrue(itemVsh.contains("layout(location = 9) flat out ivec2 veliaLightCode;"))
            assertTrue(itemFsh.contains("veliaLightCode.x >= 16"))
            assertTrue(itemFsh.contains("OIT_ALPHA_ONLY"))
            assertTrue(itemFsh.contains("OIT_ACCUMULATE"))
            assertTrue(itemFsh.contains("layout(location = 7) in vec2 veliaLocalUv;"))
            assertTrue(itemFsh.contains("textureLod(Sampler0, texCoord0, 0.0)"))
            assertTrue(!itemFsh.contains("texelFetch(Sampler0, ivec2(0, 0), 0)"))
            assertTrue(itemFsh.contains("dFdx"))
            assertTrue(itemFsh.contains("velia_sdRoundedBox"))

            val textVsh = readText("assets/minecraft/shaders/core/text.vsh")
            val textFsh = readText("assets/minecraft/shaders/core/text.fsh")
            assertTrue(textVsh.contains("AFFECTED_BY_FOG_AND_LIGHT"))
            assertTrue(textVsh.contains("Position.z < -2000.0"))
            assertTrue(textVsh.contains("+ 4000.0"))
            assertTrue(textVsh.contains("ProjMat[3][2] > 0.0"))
            assertTrue(textVsh.contains("0.980 + uiPos.z * 0.0048"))
            assertTrue(textVsh.contains("RENDERPEARL_DEPTH_IS_ZERO_TO_ONE"))
            assertTrue(textVsh.contains("invAspect"))
            assertTrue(textVsh.contains("sphericalVertexDistance = 0.0"))
            assertTrue(textVsh.contains("layout(location = 0)"))
            assertTrue(textFsh.contains("#ifdef IS_GRAYSCALE"))
            assertTrue(textFsh.contains("OIT_ALPHA_ONLY"))

            assertTrue(zip.getEntry("assets/minecraft/shaders/core/rendertype_outline.vsh") == null, "rendertype_outline.vsh override should not exist")

            for (glslPath in listOf(
                "assets/velia/shaders/post/velia_blur_vignette.fsh",
                "assets/minecraft/shaders/include/velia_common.glsl",
                "assets/minecraft/shaders/core/item.vsh",
                "assets/minecraft/shaders/core/item.fsh",
                "assets/minecraft/shaders/core/text.vsh",
                "assets/minecraft/shaders/core/text.fsh",
            )) {
                assertTrue(!readText(glslPath).contains("#moj_import"), "Unexpected #moj_import in $glslPath")
            }

            // Item model definitions and particle texture references
            assertTrue(readText("assets/velia/items/ui/carrier.json").contains("velia:item/ui/carrier"))
            assertTrue(readText("assets/velia/models/item/ui/carrier.json").contains("\"particle\""))
            assertTrue(readText("assets/velia/items/ui/sdf_quad.json").contains("minecraft:custom_model_data"))
            assertTrue(readText("assets/velia/models/item/ui/sdf_quad.json").contains("\"particle\""))
            assertTrue(readText("assets/velia/items/ui/sdf_quad_bordered.json").contains("velia:item/ui/sdf_quad_bordered"))
            assertTrue(readText("assets/velia/models/item/ui/sdf_quad_bordered.json").contains("velia:item/ui/sdf_border"))
            assertTrue(readText("assets/velia/items/ui/sdf_glow.json").contains("velia:item/ui/sdf_glow"))
            assertTrue(readText("assets/velia/models/item/ui/sdf_glow.json").contains("velia:item/ui/sdf_glow"))
            assertTrue(readText("assets/velia/items/cursor/default.json").contains("velia:item/cursor/default"))

            // Generated PNG magic headers (89 50 4E 47) and exact solid marker ARGB pixels
            val sdfPng = readBytes("assets/velia/textures/item/ui/sdf_quad.png")
            val borderPng = readBytes("assets/velia/textures/item/ui/sdf_border.png")
            val glowPng = readBytes("assets/velia/textures/item/ui/sdf_glow.png")
            val cursorPng = readBytes("assets/velia/textures/item/cursor/default.png")
            assertEquals(0x89.toByte(), sdfPng[0])
            assertEquals(0x50.toByte(), sdfPng[1])
            assertEquals(0x89.toByte(), cursorPng[0])
            assertEquals(0x50.toByte(), cursorPng[1])

            val sdfImg = ImageIO.read(ByteArrayInputStream(sdfPng))
            assertEquals(0xFEFFFFFD.toInt(), sdfImg.getRGB(0, 0))
            assertEquals(0xFEFFFFFD.toInt(), sdfImg.getRGB(8, 8))

            val borderImg = ImageIO.read(ByteArrayInputStream(borderPng))
            assertEquals(0xFEFFFFFC.toInt(), borderImg.getRGB(0, 0))
            assertEquals(0xFEFFFFFC.toInt(), borderImg.getRGB(8, 8))

            val glowImg = ImageIO.read(ByteArrayInputStream(glowPng))
            assertEquals(0xFEFFFFFB.toInt(), glowImg.getRGB(0, 0))
            assertEquals(0xFEFFFFFB.toInt(), glowImg.getRGB(8, 8))

            // Custom registered texture and auto-generated model/item definition
            assertNotNull(zip.getEntry("assets/demo/textures/gui/badge.png"))
            assertTrue(readText("assets/demo/models/item/gui/badge.json").contains("demo:gui/badge"))
            assertTrue(readText("assets/demo/items/gui/badge.json").contains("demo:item/gui/badge"))
        }
    }

    @Test
    fun `loads bundled pack entries from jar while stripping prefix and ignoring metadata`(@TempDir tempDir: Path) {
        val jarPath = tempDir.resolve("velia-test.jar")
        JarOutputStream(Files.newOutputStream(jarPath)).use { jos ->
            fun putEntry(name: String, content: String) {
                jos.putNextEntry(JarEntry(name))
                jos.write(content.toByteArray(StandardCharsets.UTF_8))
                jos.closeEntry()
            }
            putEntry("pack/pack.mcmeta", "{\"pack\":{}}")
            putEntry("pack/.DS_Store", "junk")
            putEntry("pack/assets/.DS_Store", "junk")
            putEntry("pack/assets/minecraft/shaders/core/item.vsh", "// item vsh")
            putEntry("other/ignored.txt", "ignore me")
        }

        val loaded = ResourcePackGenerator.loadFromJar(jarPath)
        assertEquals(
            setOf("assets/minecraft/shaders/core/item.vsh", "pack.mcmeta"),
            loaded.keys,
        )
        assertEquals("{\"pack\":{}}", loaded["pack.mcmeta"]!!.toString(StandardCharsets.UTF_8))
        assertEquals("// item vsh", loaded["assets/minecraft/shaders/core/item.vsh"]!!.toString(StandardCharsets.UTF_8))
    }

    @Test
    fun `registers in-memory code-only textures with and without auto item model`(@TempDir tempDir: Path) {
        val registry = VeliaResourceRegistry()

        // Pure in-memory textures with zero disk input files
        val img = BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB).apply {
            setRGB(0, 0, Color(0x22, 0xCC, 0xFF, 0xFF).rgb)
        }
        registry.registerTexture(TextureAsset.ofImage(Key.key("ext", "ui/logo"), img))
        registry.registerTexture(TextureAsset.raw(Key.key("ext", "ui/raw_tex"), AssetSource.ofBytes(byteArrayOf(1, 2, 3, 4))))

        val outZip = tempDir.resolve("in-memory-pack.zip")
        val info = ResourcePackGenerator.generateZip(registry, outZip)
        assertTrue(info.entryCount() > 0)

        ZipFile(outZip.toFile()).use { zip ->
            fun readText(entry: String): String {
                val ze = zip.getEntry(entry)
                assertNotNull(ze, "Missing zip entry: $entry")
                return zip.getInputStream(ze).readAllBytes().toString(StandardCharsets.UTF_8)
            }

            // Auto-generated quad model + item def for TextureAsset.ofImage
            val logoPng = zip.getInputStream(zip.getEntry("assets/ext/textures/ui/logo.png")).readAllBytes()
            val decodedLogo = ImageIO.read(ByteArrayInputStream(logoPng))
            assertEquals(4, decodedLogo.width)
            assertTrue(readText("assets/ext/models/item/ui/logo.json").contains("ext:ui/logo"))
            assertTrue(readText("assets/ext/items/ui/logo.json").contains("minecraft:custom_model_data"))

            // Raw texture skips model/item generation
            assertNotNull(zip.getEntry("assets/ext/textures/ui/raw_tex.png"))
            assertNull(zip.getEntry("assets/ext/models/item/ui/raw_tex.json"))
            assertNull(zip.getEntry("assets/ext/items/ui/raw_tex.json"))
        }
    }

    @Test
    fun `unreadable asset source fails loudly during pack generation`(@TempDir tempDir: Path) {
        val registry = VeliaResourceRegistry()
        registry.registerTexture(TextureAsset.of(Key.key("broken", "missing"), AssetSource { throw IOException("missing bytes") }))

        val outZip = tempDir.resolve("broken-pack.zip")
        val ex = assertThrows(IllegalStateException::class.java) {
            ResourcePackGenerator.generateZip(registry, outZip)
        }
        assertTrue(ex.message!!.contains("broken:missing"))
        assertFalse(Files.exists(outZip))
    }

    @Test
    fun `resource pack manager tracks dirty state, notifies listeners, and detects sha1 changes`(@TempDir tempDir: Path) {
        val registry = VeliaResourceRegistry()
        val manager = VeliaResourcePackManager(registry, tempDir.resolve("managed-pack.zip"))

        assertNull(manager.currentPack())
        assertTrue(manager.isDirty())

        val notifications = AtomicInteger(0)
        val listenerSub = manager.onPackBuilt { _ -> notifications.incrementAndGet() }

        val first = manager.rebuild()
        assertFalse(manager.isDirty())
        assertEquals(first, manager.currentPack())
        assertEquals(1, notifications.get())

        val iconKey = Key.key("plug", "ui/icon")
        registry.registerTexture(TextureAsset.ofBytes(iconKey, byteArrayOf(1, 2, 3, 4)))
        assertTrue(manager.isDirty())

        val second = manager.rebuild()
        assertFalse(manager.isDirty())
        assertEquals(2, notifications.get())
        assertNotEquals(first.sha1Hex(), second.sha1Hex())

        listenerSub.dispose()
        assertTrue(registry.unregisterTexture(iconKey))
        assertFalse(registry.unregisterTexture(iconKey))
        assertTrue(manager.isDirty())
        val third = manager.rebuild()
        assertEquals(2, notifications.get())
        assertEquals(first.sha1Hex(), third.sha1Hex())
    }
}
