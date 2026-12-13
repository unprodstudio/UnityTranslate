package xyz.bluspring.unitytranslate.client.gui.screen.config.entry

import xyz.bluspring.sunset.values.ConfigValue
import xyz.bluspring.unitytranslate.api.v2.client.gui.font.FontReference
import xyz.bluspring.unitytranslate.client.ClientPlatformProxy
import xyz.bluspring.unitytranslate.config.values.ValuesWrappingConfigValue

open class ConfigValuesEntry<T, V>(
    xPos: Float, yPos: Float,
    minWidth: Float, minHeight: Float,
    rootKey: String = "",
    font: FontReference = ClientPlatformProxy.instance.defaultFont,
    value: V,
) : ConfigEntry<T, V>(
    xPos, yPos, minWidth, minHeight, value, rootKey, font
) where V : ConfigValue<T>, V : ValuesWrappingConfigValue {
    private var hoveredEntry: ConfigEntry<*, *>? = null
    override val hasLabel: Boolean
        get() = this.value.showsName

    override fun init(width: Int, height: Int) {
        super.init(width, height)

        var yOffset = 16f
        val entries = this.value.configValues.map {
            val entry = fromValue(it, xPos + 8, yPos + yOffset, minWidth, minHeight, rootKey, font)
            yOffset += entry.getBounds(width, height).height + 4

            entry
        }

        var yPos = this.yPos
        for (entry in entries) {
            this.addChild(entry)
            yPos += entry.getBounds(width, height).height + 8
        }
    }
}
