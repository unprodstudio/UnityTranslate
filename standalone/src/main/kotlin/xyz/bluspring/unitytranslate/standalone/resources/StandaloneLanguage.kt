package xyz.bluspring.unitytranslate.standalone.resources

import net.minecraft.locale.Language
import net.minecraft.network.chat.FormattedText
import net.minecraft.util.FormattedCharSequence
import xyz.bluspring.unitytranslate.standalone.UnityTranslateStandalone

object StandaloneLanguage : Language() {
    private val storage = mutableMapOf<String, String>()

    init {
        // TODO: handle multiple languages
        loadFromJson(UnityTranslateStandalone::class.java.getResourceAsStream("/assets/unitytranslate/lang/en_us.json")!!, storage::put)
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
