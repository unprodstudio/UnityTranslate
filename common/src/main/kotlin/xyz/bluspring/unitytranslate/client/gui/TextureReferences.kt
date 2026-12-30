package xyz.bluspring.unitytranslate.client.gui

import xyz.bluspring.unitytranslate.PlatformProxy
import xyz.bluspring.unitytranslate.UnityTranslate
import xyz.bluspring.unitytranslate.api.v2.client.gui.TextureReference
import java.nio.file.FileSystems
import java.nio.file.Paths

object TextureReferences {
    object Gui {
        @JvmField val LOGO = gui("icon_transparent")

        private fun gui(name: String): TextureReference = texture("gui", name)
    }

    object GuiSprites {
        @JvmField val RESET = guiSprite("reset")

        private fun guiSprite(name: String): TextureReference = sprite("gui", name)
    }

    private fun texture(type: String, name: String): TextureReference {
        // If we're on Minecraft, all of this just exists for us.
        if (!PlatformProxy.instance.isStandalone())
            return TextureReference.minecraftTexture("${UnityTranslate.MOD_ID}:textures/$type/$name.png")

        return file(type, name)
    }

    private fun sprite(spriteAtlas: String, name: String): TextureReference {
        // If we're on Minecraft, all of this just exists for us.
        if (!PlatformProxy.instance.isStandalone())
            return TextureReference.minecraftSprite("minecraft:$spriteAtlas", "${UnityTranslate.MOD_ID}:$name")

        return file("$spriteAtlas/atlas", name)
    }

    private fun file(type: String, name: String): TextureReference {
        val resourceName = "/assets/${UnityTranslate.MOD_ID}/textures/$type/$name.png"
        val uri = UnityTranslate::class.java.getResource(resourceName)?.toURI()
            ?: throw IllegalStateException("Texture \"$name.png\" of type $type does not exist in UnityTranslate's files!")

        val path = if (uri.scheme == "jar") {
            val fs = try { FileSystems.getFileSystem(uri) } catch (_: Throwable) { null }
                .let { if (it?.isOpen == true) it else null }
                ?: FileSystems.newFileSystem(uri, mapOf<String, Any?>())
            fs.getPath(resourceName)
        } else Paths.get(uri)

        return TextureReference.file(path)
    }
}
