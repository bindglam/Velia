package io.github.bindglam.velia.resource

import net.kyori.adventure.key.Key
import java.util.concurrent.ConcurrentHashMap

class VeliaResourceRegistry : ResourceRegistry {
    private val fontsMap = ConcurrentHashMap<Key, FontAsset>()
    private val modelsMap = ConcurrentHashMap<Key, ModelAsset>()
    private val texturesMap = ConcurrentHashMap<Key, TextureAsset>()

    override fun registerFont(font: FontAsset) {
        fontsMap[font.key()] = font
    }

    override fun registerModel(model: ModelAsset) {
        modelsMap[model.key()] = model
    }

    override fun registerTexture(texture: TextureAsset) {
        texturesMap[texture.key()] = texture
    }

    override fun font(key: Key): FontAsset? = fontsMap[key]

    override fun model(key: Key): ModelAsset? = modelsMap[key]

    override fun texture(key: Key): TextureAsset? = texturesMap[key]

    override fun fonts(): Collection<FontAsset> = fontsMap.values.toList()

    override fun models(): Collection<ModelAsset> = modelsMap.values.toList()

    override fun textures(): Collection<TextureAsset> = texturesMap.values.toList()
}
