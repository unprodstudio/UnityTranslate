package xyz.bluspring.unitytranslate.standalone.resources

import com.mojang.blaze3d.pipeline.ShaderSource
import com.mojang.renderpearl.api.pipeline.ShaderType
import net.minecraft.resources.FileToIdConverter
import net.minecraft.resources.Identifier
import xyz.bluspring.unitytranslate.UnityTranslate
import xyz.bluspring.unitytranslate.standalone.UnityTranslateStandalone
import net.minecraft.client.renderer.ShaderManager as MinecraftShaderManager

object ShaderManager : ShaderSource {
    //private val includes = MinecraftShaderManager.listAllIncludes(StandaloneResourceManager)
    private val includes: MutableMap<Identifier, ShaderSource.CachedIncludeSource?> = mutableMapOf()

    override fun getShader(id: Identifier, type: ShaderType): String? {
        val location = FileToIdConverter("shaders", type.extension)
            .idToFile(id)

        return try {
            UnityTranslateStandalone::class.java.classLoader.getResource("assets/${location.namespace}/${location.path}")?.readText()
        } catch (e: Throwable) {
            UnityTranslate.logger.error("Couldn't preload shader $location", e)
            null
        }
    }

    override fun getInclude(id: Identifier): ShaderSource.CachedIncludeSource? = this.includes.computeIfAbsent(id) { id ->
        try {
            val includeId = MinecraftShaderManager.SHADER_INCLUDE_CONVERTER.idToFile(id)
            val contents = UnityTranslateStandalone::class.java.classLoader.getResource("assets/${includeId.namespace}/${includeId.path.removeSuffix(".glsl")}")
                ?.readText()

            if (contents != null)
                ShaderSource.CachedIncludeSource.create(includeId, contents)
            else null
        } catch (e: Throwable) {
            UnityTranslate.logger.error("Couldn't load include source $id!", e)
            null
        }
    }

    override fun close() {
        this.includes.values.forEach { it?.close() }
    }
}
