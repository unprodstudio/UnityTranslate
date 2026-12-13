package xyz.bluspring.unitytranslate.client.gui.screen.config

import xyz.bluspring.sunset.values.ConfigCategory
import xyz.bluspring.sunset.values.ConfigValue
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIElement
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.gui.font.FontReference
import xyz.bluspring.unitytranslate.api.v2.client.util.ScreenRectangle
import xyz.bluspring.unitytranslate.api.v2.config.ConfigHolder
import xyz.bluspring.unitytranslate.api.v2.display.text.TextComponent
import xyz.bluspring.unitytranslate.api.v2.util.ARGBHelper
import xyz.bluspring.unitytranslate.client.ClientPlatformProxy
import xyz.bluspring.unitytranslate.client.gui.screen.config.entry.ConfigEntry
import xyz.bluspring.unitytranslate.config.SunsetConfigHolder
import xyz.bluspring.unitytranslate.config.values.HiddenConfigValue
import xyz.bluspring.unitytranslate.config.values.ValuesWrappingConfigValue

class ConfigSection(val parent: UnityTranslateConfigScreen, val id: String, val config: Collection<ConfigHolder>) : UIElement() {
    companion object {
        const val SIDEBAR_WIDTH = 175
    }

    override fun init(width: Int, height: Int) {
        super.init(width, height)
        val font = ClientPlatformProxy.instance.defaultFont
        var offsetY = font.lineHeight + 2f

        for (config in this.config) {
            if (config is SunsetConfigHolder) {
                for (value in config.config.rootCategory.value) {
                    if (value is HiddenConfigValue)
                        continue

                    val entry = ConfigEntry.fromValue(value, SIDEBAR_WIDTH + 12f, offsetY, 100f, font.lineHeight.toFloat(), "config.unitytranslate.$id", font)
                    offsetY += entry.getBounds(width, height).height + 4

                    this.addChild(entry)
                }
            }
        }
    }

    override fun setupChildren(width: Int, height: Int) {
        super.setupChildren(width.coerceAtMost(600), height)
    }

    override fun bounds(screenWidth: Int, screenHeight: Int): ScreenRectangle {
        return ScreenRectangle(SIDEBAR_WIDTH + 12, 0, this.children.maxOfOrNull { it.getBounds(screenWidth, screenHeight).width } ?: 0, this.children.sumOf { it.getBounds(screenWidth, screenHeight).height })
    }

    fun calculateSidebarHeight(font: FontReference): Float {
        var offsetY = 16f

        for (config in this.config) {
            if (config is SunsetConfigHolder) {
                for (value in config.config.rootCategory.value) {
                    offsetY += 2
                    offsetY += this.recursiveCalculateSidebarHeight(font, value)
                }
            }
        }

        return offsetY
    }

    private fun recursiveCalculateSidebarHeight(font: FontReference, value: ConfigValue<*>): Float {
        if (value is HiddenConfigValue) return 0f

        var offsetY = 0f
        offsetY += font.lineHeight + 4

        if (value is ConfigCategory) {
            for (configValue in value.value) {
                offsetY += this.recursiveCalculateSidebarHeight(font, configValue)
            }
        } else if (value is ValuesWrappingConfigValue) {
            for (configValue in value.configValues) {
                offsetY += this.recursiveCalculateSidebarHeight(font, configValue)
            }
        }

        return offsetY
    }

    fun submitSidebar(graphics: UIGraphics, font: FontReference, partialTick: Float, offsetYFinal: Float): Float {
        var offsetY = offsetYFinal
        graphics.centeredText(font, TextComponent.translatable("config.unitytranslate.$id")
            .withStyle { it.withBold(true) }, 87.5f, offsetY, -1, true)
        offsetY += 16

        for (config in this.config) {
            if (config is SunsetConfigHolder) {
                for (configValue in config.config.rootCategory.value) {
                    if (configValue is HiddenConfigValue) continue

                    offsetY += 2
                    offsetY = this.recursiveSubmitSidebarEntry(graphics, font, configValue, 8, offsetY)
                }
            }
        }

        return offsetY
    }

    private fun recursiveSubmitSidebarEntry(graphics: UIGraphics, font: FontReference, value: ConfigValue<*>, offsetX: Int, offsetYFinal: Float): Float {
        if (value is HiddenConfigValue) return 0f

        var offsetY = offsetYFinal
        val distance = 1f - (((offsetX - 8f) / 16f) / 6f)

        graphics.text(font, font.substr(TextComponent.translatable("config.unitytranslate.$id${value.fullId}"), SIDEBAR_WIDTH - offsetX), offsetX.toFloat(), offsetY,
            ARGBHelper.colorFromFloat(1f, distance, distance, distance), true)
        offsetY += font.lineHeight + 4

        if (value is ConfigCategory) {
            for (configValue in value.value) {
                if (configValue is HiddenConfigValue) continue
                offsetY = recursiveSubmitSidebarEntry(graphics, font, configValue, offsetX + 16, offsetY)
            }
        } else if (value is ValuesWrappingConfigValue) {
            for (configValue in value.configValues) {
                if (configValue is HiddenConfigValue) continue
                offsetY = recursiveSubmitSidebarEntry(graphics, font, configValue, offsetX + 16, offsetY)
            }
        }

        return offsetY
    }

    private inline fun getOffsets(): Pair<Float, Float> {
        val viewportWidth = ClientPlatformProxy.instance.viewportWidth
        val xOffset = if (viewportWidth >= 600) {
            val width = 600f
            val centerX = width / 2f
            (viewportWidth / 2f) - centerX
        } else {
            0f
        }

        val yOffset = 16f
        return (xOffset - SIDEBAR_WIDTH - 4) to yOffset
    }

    override fun submit(graphics: UIGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        graphics.pushMatrix()
        graphics.translate(0f, 8f)
        val centeredX = ((graphics.width - SIDEBAR_WIDTH) / 2f)
        graphics.centeredText(ClientPlatformProxy.instance.defaultFont, TextComponent.translatable("config.unitytranslate.$id")
            .withStyle { it.withBold(true) }, centeredX, 0f, -1, true)

        val lineWidth = 45f
        val lineY = 10f
        val lineColor = ARGBHelper.color(240, 200, 200, 200)
        graphics.fill(centeredX - lineWidth, lineY, centeredX, lineY + 1f, 0, lineColor, 0, lineColor)
        graphics.fill(centeredX, lineY, centeredX + lineWidth, lineY + 1f, lineColor, 0, lineColor, 0)

        graphics.popMatrix()
        graphics.pushMatrix()

        val [xOffset, yOffset] = this.getOffsets()
        graphics.translate(xOffset, yOffset)
        super.submit(graphics, partialTick, mouseX - xOffset.toInt(), mouseY - yOffset.toInt())
        graphics.popMatrix()
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        val [xOffset, yOffset] = this.getOffsets()
        return super.mouseClicked(mouseX - xOffset, mouseY - yOffset, button)
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        val [xOffset, yOffset] = this.getOffsets()
        return super.mouseReleased(mouseX - xOffset, mouseY - yOffset, button)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        val [xOffset, yOffset] = this.getOffsets()
        return super.mouseScrolled(mouseX - xOffset, mouseY - yOffset, scrollX, scrollY)
    }
}
