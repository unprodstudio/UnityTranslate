package xyz.bluspring.unitytranslate.client.gui.screen.config.entry

import xyz.bluspring.unitytranslate.api.v2.client.gui.element.DropdownList
import xyz.bluspring.unitytranslate.api.v2.client.gui.font.FontReference
import xyz.bluspring.unitytranslate.api.v2.config.NameProvidingEntry
import xyz.bluspring.unitytranslate.api.v2.config.TooltipProvidingEntry
import xyz.bluspring.unitytranslate.api.v2.display.text.TextComponent
import xyz.bluspring.unitytranslate.client.ClientPlatformProxy
import xyz.bluspring.unitytranslate.config.values.DispatchedDropdownReflectingConfigValue
import xyz.bluspring.unitytranslate.util.OrderedEntry.Companion.toOrdered

class DispatchedDropdownConfigEntry<T : Any>(
    xPos: Float, yPos: Float,
    minWidth: Float, minHeight: Float,
    rootKey: String = "",
    font: FontReference = ClientPlatformProxy.instance.defaultFont,
    value: DispatchedDropdownReflectingConfigValue<T>,
) : ConfigValuesEntry<T, DispatchedDropdownReflectingConfigValue<T>>(xPos, yPos, minWidth, minHeight, rootKey, font, value) {
    override fun init(width: Int, height: Int) {
        super.init(width, height)
        this.addChild(DropdownList(width - this.minWidth - 4, this.yPos - 4, this.minWidth, this.minHeight, this.font,
            { this.value.values.toOrdered() }, { value ->
                if (value.value is NameProvidingEntry)
                    TextComponent.translatable("${value.value.serializedName}.name")
                else
                    TextComponent.translatable("${this.rootKey}${this.value.fullId}.${this.value.typeGetter(value.value)}")
            }, this.value::wrappedValue,
            tooltip = { entry ->
                (if (entry?.value is NameProvidingEntry)
                    TextComponent.translatableWithFallback("${entry.value.serializedName}.description", "")
                else if (entry != null)
                    TextComponent.translatableWithFallback("${this.rootKey}${this.value.fullId}.${this.value.typeGetter(entry.value)}.description", "")
                else TextComponent.empty()).apply {
                    if (entry?.value is TooltipProvidingEntry) {
                        for (tooltip in entry.value.tooltip) {
                            if (tooltip.translationKey.isBlank()) {
                                if (!this.string.isBlank())
                                    this.append("\n")

                                continue
                            }

                            if (!this.string.isBlank())
                                this.append("\n")

                            this.append(TextComponent.translatable(tooltip.translationKey, *tooltip.args.toTypedArray()).withColor(tooltip.color))
                        }
                    }
                }
            }
        ))
    }
}
