package xyz.bluspring.unitytranslate.standalone.resources

import net.minecraft.resources.Identifier
import net.minecraft.server.packs.PackResources
import net.minecraft.server.packs.resources.Resource
import net.minecraft.server.packs.resources.ResourceManager
import xyz.bluspring.unitytranslate.plugin.PluginManager
import java.util.*
import java.util.stream.Stream

object StandaloneResourceManager : ResourceManager {
    override fun getNamespaces(): Set<String> {
        return setOf("minecraft", "unitytranslate") + PluginManager.plugins.map { it.key.id }
    }

    override fun getResourceStack(location: Identifier): List<Resource> {
        TODO("Not yet implemented")
    }

    override fun listResources(
        directory: String,
        selector: ResourceManager.Selector
    ): Map<Identifier, Resource> {
        TODO("Not yet implemented")
    }

    override fun listResourceStacks(
        directory: String,
        selector: ResourceManager.Selector
    ): Map<Identifier, List<Resource>> {
        TODO("Not yet implemented")
    }

    override fun listPacks(): Stream<PackResources> {
        TODO("Not yet implemented")
    }

    override fun getResource(location: Identifier): Optional<Resource> {
        TODO("Not yet implemented")
    }
}
