package xyz.bluspring.unitytranslate.standalone

import net.lenni0451.classtransform.TransformerManager
import net.lenni0451.classtransform.utils.loader.EnumLoaderPriority
import net.lenni0451.classtransform.utils.loader.InjectionClassLoader
import net.lenni0451.classtransform.utils.tree.BasicClassProvider
import java.io.File
import java.net.URL
import java.net.URLClassLoader

object Main {
    @JvmStatic
    fun main(args: Array<out String>) {
        val mainClassLoader = Thread.currentThread().contextClassLoader

        val urls = mutableListOf<URL>()

        // first load what the main class loader has, in case this is loaded from dev.
        if (mainClassLoader is URLClassLoader)
            urls.addAll(mainClassLoader.urLs)

        // then add the current class path. we do it here so the top guy has priority.
        val javaUrls = System.getProperty("java.class.path")?.let { classPath ->
            classPath.split(File.pathSeparator).map {
                File(it).toURI().toURL()
            }
        } ?: emptyList()

        // init ClassTransform, so we can make Blaze3D generally independent of Minecraft.
        val classProvider = BasicClassProvider(mainClassLoader)
        val transformer = TransformerManager(classProvider)

        for (transformerName in listOf(
            "WindowTransform",
        ))
            transformer.addTransformer("xyz.bluspring.unitytranslate.standalone.transformer.$transformerName")

        val classLoader = InjectionClassLoader(transformer, mainClassLoader, *(urls.filter { it.file.endsWith("minecraft-${StandaloneShared.metadata.minecraftVersion}.jar") }
            + javaUrls).toTypedArray())
        classLoader.setPriority(EnumLoaderPriority.CUSTOM_FIRST)

        // go away, fuck off
        classLoader.addProtectedPackage("org.apache.logging")
        classLoader.addProtectedPackage("org.slf4j")

        Thread.currentThread().contextClassLoader = classLoader
//        System.load("C:\\Program Files\\RenderDoc\\renderdoc.dll")
        classLoader.executeMain("xyz.bluspring.unitytranslate.standalone.UnityTranslateStandalone", "init", *args)
    }
}
