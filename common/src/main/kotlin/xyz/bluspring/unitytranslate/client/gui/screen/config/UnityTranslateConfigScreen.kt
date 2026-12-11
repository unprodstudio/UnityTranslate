package xyz.bluspring.unitytranslate.client.gui.screen.config

import it.unimi.dsi.fastutil.objects.ReferenceArraySet
import kotlinx.coroutines.Deferred
import xyz.bluspring.sunset.SunsetConfig
import xyz.bluspring.unitytranslate.PlatformProxy
import xyz.bluspring.unitytranslate.UnityTranslateApiImpl
import xyz.bluspring.unitytranslate.api.v2.UnityTranslateApi
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.gui.element.MovableUIElement
import xyz.bluspring.unitytranslate.api.v2.client.gui.element.StackedScrollableUIElement
import xyz.bluspring.unitytranslate.api.v2.client.gui.element.UIButton
import xyz.bluspring.unitytranslate.api.v2.client.gui.screen.UTScreen
import xyz.bluspring.unitytranslate.api.v2.display.text.TextComponent
import xyz.bluspring.unitytranslate.api.v2.util.ARGBHelper
import xyz.bluspring.unitytranslate.api.v2.util.ARGBHelper.withAlpha
import xyz.bluspring.unitytranslate.client.ClientPlatformProxy
import xyz.bluspring.unitytranslate.client.gui.LogoTransitionOverlay
import xyz.bluspring.unitytranslate.config.values.HiddenConfigValue

class UnityTranslateConfigScreen : UTScreen() {
    private val sections = mutableListOf<MovableUIElement<ConfigSection>>()

    private operator fun MutableList<MovableUIElement<ConfigSection>>.plusAssign(section: ConfigSection) {
        this += MovableUIElement(section)
    }

    val focused = ReferenceArraySet<ConfigSection>()
    val queuedTasks = mutableMapOf<String, Deferred<*>>()

    override fun init(width: Int, height: Int) {
        super.init(width, height)
        this.sections.clear()
        this.sections += ConfigSection(this, "unitytranslate_common", listOf(UnityTranslateApiImpl.configs["unitytranslate_common"]!!))
        this.sections += ConfigSection(this, "unitytranslate_client", listOf(UnityTranslateApiImpl.configs["unitytranslate_client"]!!))
        this.sections += ConfigSection(this, "unitytranslate_server", listOf(UnityTranslateApiImpl.configs["unitytranslate_server"]!!))

        val keys = UnityTranslateApiImpl.configs.keys.toMutableList()
        keys.remove("unitytranslate_common")
        keys.remove("unitytranslate_client")
        keys.remove("unitytranslate_server")
        keys.remove("unitytranslate_theme")
        val pluginConfigs = mutableListOf<SunsetConfig>()

        for (key in keys.sorted()) {
            pluginConfigs += UnityTranslateApiImpl.configs[key]!!
        }

        this.sections += ConfigSection(this, "plugins", pluginConfigs)

        val font = ClientPlatformProxy.instance.defaultFont
        this.addChild(StackedScrollableUIElement(ConfigSection.SIDEBAR_WIDTH + 4, 6, width - 175 - 4, height - 24 - 6, 24f, this.sections))
        this.addChild(UIButton(width - 80f, height - 20f, 75f, 16f, TextComponent.translatable("unitytranslate.button.done"), font) {
            ClientPlatformProxy.instance.closeScreen()
        })

        this.addChild(UIButton(width - 80f - 80f, height - 20f, 75f, 16f, TextComponent.translatable("unitytranslate.button.reset_all"), font) {
            for (section in this.sections) {
                for (config in section.wrapped.config) {
                    for (value in config.rootCategory.value) {
                        if (value is HiddenConfigValue)
                            continue

                        value.resetToDefault()
                    }
                }
            }
        })
    }

    override fun submit(graphics: UIGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        graphics.fill(0f, 0f, graphics.width.toFloat(), graphics.height.toFloat(),
            ARGBHelper.colorFromFloat(0.2f, 0f, 0f, 0f),
            ARGBHelper.colorFromFloat(0.6f, 0f, 0f, 0f)
        )

        val font = UnityTranslateApi.instance.client.defaultFont

        val sectionHeight = this.sections.sumOf { it.wrapped.calculateSidebarHeight(font).toDouble() + 8.0 }.toFloat() + 16f // Kotlin why do you not permit floats in this?

        run {
            val logoSize = 64f
            val logoX = ConfigSection.SIDEBAR_WIDTH / 2f - (logoSize / 2f)
            val logoY = logoSize / 2f - 16f
            graphics.blit(logoX, logoY, logoX + logoSize, logoY + logoSize, 0f, 0f, 1f, 1f, LogoTransitionOverlay.logoTexture)

            graphics.centeredText(font, TextComponent.literal("UnityTranslate").withStyle { it.withBold(true) }, logoX + (logoSize / 2f), logoY + logoSize + 12f, -1, true)
            graphics.centeredText(font, TextComponent.literal("v${PlatformProxy.instance.version} - ${PlatformProxy.instance.platform.name} ${PlatformProxy.instance.platform.gameVersion ?: PlatformProxy.instance.platform.version}"), logoX + (logoSize / 2f), logoY + logoSize + 12f + (font.lineHeight + 2),
                ARGBHelper.opaque(0xAAAAAA), true)

            val lineWidth = 45f
            val lineY = logoY + logoSize + 12f + ((font.lineHeight + 2) * 2)
            val lineColor = ARGBHelper.color(240, 200, 200, 200)
            val centeredX = logoX + (logoSize / 2f)
            graphics.fill(centeredX - lineWidth, lineY, centeredX, lineY + 1f, 0, lineColor, 0, lineColor)
            graphics.fill(centeredX, lineY, centeredX + lineWidth, lineY + 1f, lineColor, 0, lineColor, 0)
        }

        graphics.pushMatrix()
        if (sectionHeight < graphics.height)
            graphics.translate(0f, graphics.height / 2f - (sectionHeight / 2f))

        var offsetY = 112f
        for (section in this.sections) {
            offsetY += 8f
            offsetY = section.wrapped.submitSidebar(graphics, font, partialTick, offsetY)
        }

        graphics.popMatrix()

//        graphics.enableScissor(175 + 4, 6, graphics.width - 175 - 4, graphics.height - 24 - 6)
        graphics.fill(175f + 4, 6f, graphics.width.toFloat(), graphics.height.toFloat() - 24, 0.withAlpha(0.4f))

        super.submit(graphics, partialTick, mouseX, mouseY)

//        graphics.disableScissor()
    }
}
