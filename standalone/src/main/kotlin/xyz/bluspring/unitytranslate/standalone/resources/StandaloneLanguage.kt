package xyz.bluspring.unitytranslate.standalone.resources

import net.minecraft.network.chat.FormattedText
import net.minecraft.util.FormattedCharSequence
import xyz.bluspring.unitytranslate.plugin.PluginManager
import xyz.bluspring.unitytranslate.standalone.UnityTranslateStandalone
import java.nio.file.FileSystems
import kotlin.io.path.exists
import kotlin.io.path.inputStream
import kotlin.io.path.listDirectoryEntries
import net.minecraft.locale.Language as I18nLanguage

object StandaloneLanguage : I18nLanguage() {
    const val DEFAULT_LANG = "en_us"

    private val storage = mutableMapOf<String, String>()
    var languageCode: String = DEFAULT_LANG
        set(value) {
            field = value
            loadFromJson(UnityTranslateStandalone::class.java.getResourceAsStream("/assets/unitytranslate/lang/$DEFAULT_LANG.json")!!, storage::put)

            if (field != DEFAULT_LANG)
                loadFromJson(UnityTranslateStandalone::class.java.getResourceAsStream("/assets/unitytranslate/lang/$field.json")!!, storage::put)

            for (url in PluginManager.classLoader.getResources("unitytranslate.plugin.json")) {
                val uri = url.toURI()
                val fs = try { FileSystems.getFileSystem(uri) } catch (_: Throwable) { null }
                    .let { if (it?.isOpen == true) it else null }
                    ?: FileSystems.newFileSystem(uri, mapOf<String, Any?>())

                val assetsPath = fs.getPath("assets")
                assetsPath.listDirectoryEntries().forEach { path ->
                    val langPath = path.resolve("lang")
                    if (langPath.exists()) {
                        val enLangPath = langPath.resolve("$DEFAULT_LANG.json")

                        if (enLangPath.exists())
                            enLangPath.inputStream().use { b -> loadFromJson(b, storage::put) }

                        if (field != DEFAULT_LANG) {
                            val customLangPath = langPath.resolve("$field.json")

                            if (customLangPath.exists())
                                customLangPath.inputStream().use { b -> loadFromJson(b, storage::put) }
                        }
                    }
                }
            }
        }

    fun reload() {
        this.languageCode = this.languageCode
    }

    override fun getOrDefault(elementId: String, defaultValue: String): String {
        return storage.getOrDefault(elementId, defaultValue)
    }

    override fun has(elementId: String): Boolean {
        return storage.contains(elementId)
    }

    override fun isDefaultRightToLeft(): Boolean {
        return false
    }

    override fun getVisualOrder(logicalOrderText: FormattedText): FormattedCharSequence {
        TODO("Not yet implemented")
    }
}
