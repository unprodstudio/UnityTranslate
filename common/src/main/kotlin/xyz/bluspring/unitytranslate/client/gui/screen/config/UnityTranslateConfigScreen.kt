package xyz.bluspring.unitytranslate.client.gui.screen.config

import it.unimi.dsi.fastutil.objects.ReferenceArraySet
import kotlinx.coroutines.Deferred
import xyz.bluspring.sunset.SunsetConfig
import xyz.bluspring.unitytranslate.UnityTranslateApiImpl
import xyz.bluspring.unitytranslate.api.v2.UnityTranslateApi
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.gui.element.MovableUIElement
import xyz.bluspring.unitytranslate.api.v2.client.gui.screen.UTScreen
import xyz.bluspring.unitytranslate.api.v2.util.ARGBHelper
import xyz.bluspring.unitytranslate.api.v2.util.ARGBHelper.withAlpha

class UnityTranslateConfigScreen : UTScreen() {
    private val sections = mutableListOf<MovableUIElement<ConfigSection>>()

    private operator fun MutableList<MovableUIElement<ConfigSection>>.plusAssign(section: ConfigSection) {
        this += MovableUIElement(section)
    }

    val focused = ReferenceArraySet<ConfigSection>()
    val queuedTasks = mutableMapOf<String, Deferred<*>>()

    override fun init(width: Int, height: Int) {
        super.init(width, height)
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

        for (element in this.sections) {
            element.setup(width, height)
        }
    }

    override fun submit(graphics: UIGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        graphics.fill(0f, 0f, graphics.width.toFloat(), graphics.height.toFloat(),
            ARGBHelper.colorFromFloat(0.2f, 0f, 0f, 0f),
            ARGBHelper.colorFromFloat(0.6f, 0f, 0f, 0f)
        )

        val font = UnityTranslateApi.instance.client.defaultFont

        val sectionHeight = this.sections.sumOf { it.wrapped.calculateSidebarHeight(font).toDouble() + 8.0 }.toFloat() + 16f // Kotlin why do you not permit floats in this?

        graphics.pushMatrix()
        if (sectionHeight < graphics.height)
            graphics.translate(0f, graphics.height / 2f - (sectionHeight / 2f))

        var offsetY = 0f
        for (section in this.sections) {
            offsetY += 8f
            offsetY = section.wrapped.submitSidebar(graphics, font, partialTick, offsetY)
        }

        graphics.popMatrix()

        graphics.enableScissor(175 + 4, 6, graphics.width - 175 - 4, graphics.height - 24 - 6)
        graphics.fill(175f + 4, 6f, graphics.width.toFloat(), graphics.height.toFloat() - 24, 0.withAlpha(0.4f))

        graphics.pushMatrix()
        offsetY = 8f
        for (section in this.sections) {
            graphics.pushMatrix()
            graphics.translate(0f, offsetY)
            section.submit(graphics, partialTick, mouseX, mouseY - offsetY.toInt())
            offsetY += section.bounds().height + 24
            graphics.popMatrix()
        }

        graphics.popMatrix()

        super.submit(graphics, partialTick, mouseX, mouseY)

        graphics.disableScissor()
    }
}
