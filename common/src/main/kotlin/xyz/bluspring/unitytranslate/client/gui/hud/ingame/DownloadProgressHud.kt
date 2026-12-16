package xyz.bluspring.unitytranslate.client.gui.hud.ingame

import xyz.bluspring.unitytranslate.api.v2.client.gui.UIElement
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.gui.element.scroll.ScrollHandler
import xyz.bluspring.unitytranslate.api.v2.client.gui.element.scroll.ScrollableElement
import xyz.bluspring.unitytranslate.api.v2.client.theme.ThemeConfig
import xyz.bluspring.unitytranslate.api.v2.client.util.ScreenRectangle
import xyz.bluspring.unitytranslate.api.v2.config.ColorConfig
import xyz.bluspring.unitytranslate.api.v2.display.text.TextComponent
import xyz.bluspring.unitytranslate.api.v2.download.DownloadHelper.bytesToNearestLarge
import xyz.bluspring.unitytranslate.api.v2.download.DownloadInfo
import xyz.bluspring.unitytranslate.api.v2.download.DownloadInfo.Mutable
import xyz.bluspring.unitytranslate.client.ClientPlatformProxy
import java.net.URI
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.name

class DownloadProgressHud : UIElement(), ScrollableElement {
    override val scrollHandler = ScrollHandler(this, enableScrollX = false)

    val currentDownloads: Map<Path, DownloadInfo>
        get() {
//            return DownloadHelper.activeDownloads

            return mapOf(
                Path("fake_dumb_file.txt") to Mutable(Path("fake_dumb_file.txt"), URI("https://example.com").toURL()),
                Path("fake_dumb_file2.txt") to Mutable(Path("fake_dumb_file.txt"), URI("https://example.com").toURL()),
                Path("fake_dumb_file3.txt") to Mutable(Path("fake_dumb_file.txt"), URI("https://example.com").toURL()),
                Path("fake_dumb_file4.txt") to Mutable(Path("fake_dumb_file.txt"), URI("https://example.com").toURL()),
                Path("fake_dumb_file5.txt") to Mutable(Path("fake_dumb_file.txt"), URI("https://example.com").toURL()),
            )
        }

    override var x: Float = 0f
    override var y: Float = 0f
    override var width: Float = 0f
    override var height: Float = 0f

    override val maxScrollX: Float = 0f
    override val maxScrollY: Float
        get() = (ClientPlatformProxy.instance.defaultFont.lineHeight * 2 + 4) * currentDownloads.size.toFloat()

    override fun init(width: Int, height: Int) {
        super.init(width, height)

        this.x = width - 200f
        this.y = height - 100f
        this.width = 200f
        this.height = 100f
    }

    override fun bounds(
        screenWidth: Int,
        screenHeight: Int
    ): ScreenRectangle {
        if (this.currentDownloads.isNotEmpty()) {
            val width = 200
            val height = 100

            return ScreenRectangle(screenWidth - width, screenHeight - height, width, height)
        }

        return ScreenRectangle.EMPTY
    }

    override fun submit(graphics: UIGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        super.submit(graphics, partialTick, mouseX, mouseY)

        val downloads = this.currentDownloads.toMap()
        if (downloads.isNotEmpty()) {
            val bounds = this.bounds()

//            graphics.enableScissor(bounds.left, bounds.top, bounds.width, bounds.height)
            graphics.fill(bounds.left.toFloat(), bounds.top.toFloat(), bounds.right.toFloat(), bounds.bottom.toFloat(), ColorConfig.separateMatrix(ThemeConfig.downloadBackground))
            graphics.outline(bounds.left.toFloat(), bounds.top.toFloat(), bounds.right.toFloat(), bounds.bottom.toFloat(), 1f, ColorConfig.separateMatrix(ThemeConfig.downloadOutline))

            val font = ClientPlatformProxy.instance.defaultFont
            val textColor = ThemeConfig.downloadText

            val x = bounds.left + 2
            var y = bounds.top + 2

            graphics.text(font, TextComponent.literal("Downloading ${downloads.size} files..."), x.toFloat(), y.toFloat(), textColor, true)
            y += font.lineHeight

            val downloadBarBgMatrix = ColorConfig.separateMatrix(ThemeConfig.downloadProgressBackground)
            val downloadBarFillMatrix = ColorConfig.separateMatrix(ThemeConfig.downloadProgressFill)

            for ([path, info] in downloads) {
                graphics.text(font, TextComponent.literal("Downloading ${path.name}"), x.toFloat(), y.toFloat(), textColor, false)
                graphics.fill(x.toFloat(), y.toFloat() + font.lineHeight, bounds.right.toFloat() - 2, y.toFloat() + font.lineHeight + 2, downloadBarBgMatrix)
                graphics.fill(x.toFloat(), y.toFloat() + font.lineHeight, x.toFloat() + ((bounds.width - 4) * info.progress).toFloat(), y.toFloat() + font.lineHeight + 2, downloadBarFillMatrix)
                graphics.text(font, TextComponent.literal("${info.downloadedBytes.bytesToNearestLarge()} / ${info.totalBytes.bytesToNearestLarge()}"), x.toFloat(), y.toFloat() + font.lineHeight + 5, textColor, false)

                y += font.lineHeight * 2 + 4
            }

            this.scrollHandler.submitScrollbar(graphics, partialTick, mouseX, mouseY)

//            graphics.disableScissor()
        }
    }
}
