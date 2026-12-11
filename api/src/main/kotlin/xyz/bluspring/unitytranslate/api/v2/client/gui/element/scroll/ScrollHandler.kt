package xyz.bluspring.unitytranslate.api.v2.client.gui.element.scroll

import org.joml.Math
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.theme.ThemeConfig
import xyz.bluspring.unitytranslate.api.v2.config.ColorConfig

class ScrollHandler(private val parent: ScrollableElement) {
    var scrollX: Float = 0f
        private set
    var scrollY: Float = 0f
        private set

    val maxScrollX: Float
        get() = this.parent.maxScrollX
    val maxScrollY: Float
        get() = this.parent.maxScrollY

    private var clickedThumbX = false
    private var clickedThumbY = false

    private val scrollbarXWidth: Float
        get() = this.parent.width * (this.parent.width / (this.parent.width + this.maxScrollX))

    private val scrollbarYHeight: Float
        get() = this.parent.height * (this.parent.height / (this.parent.height + this.maxScrollY))

    private val scrollbarSize: Float = 3f

    fun submitScrollbar(graphics: UIGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        if (scrollbarYHeight < this.parent.height) {
            val scrollYOffset = (this.scrollY / this.maxScrollY) * (this.parent.height - scrollbarYHeight)

            graphics.fill(this.parent.x + this.parent.width - this.scrollbarSize, this.parent.y.toFloat(), this.parent.x + this.parent.width.toFloat(), this.parent.y + this.parent.height.toFloat(), ColorConfig.separateMatrix(ThemeConfig.scrollbarBackground))
            graphics.fill(this.parent.x + this.parent.width - this.scrollbarSize, this.parent.y.toFloat() + scrollYOffset, this.parent.x + this.parent.width.toFloat(), this.parent.y + scrollbarYHeight + scrollYOffset, ColorConfig.separateMatrix(ThemeConfig.scrollbar))
        }

        if (scrollbarXWidth < this.parent.width) {
            val scrollXOffset = (this.scrollY / this.maxScrollY) * (this.parent.height - scrollbarYHeight)

            graphics.fill(this.parent.x.toFloat(), this.parent.y + this.parent.height - this.scrollbarSize, this.parent.x + this.parent.width.toFloat(), this.parent.y + this.parent.height.toFloat(), ColorConfig.separateMatrix(ThemeConfig.scrollbarBackground))
            graphics.fill(this.parent.x.toFloat() + scrollXOffset, this.parent.y + this.parent.height - this.scrollbarSize, this.parent.x + this.scrollbarXWidth + scrollXOffset, this.parent.y + this.parent.height.toFloat(), ColorConfig.separateMatrix(ThemeConfig.scrollbar))
        }

        if (this.clickedThumbX)
            this.scrollX = Math.clamp(0f, this.maxScrollX, ((mouseX.toFloat() - this.parent.y) / this.parent.width) * this.maxScrollX)

        if (this.clickedThumbY)
            this.scrollY = Math.clamp(0f, this.maxScrollY, ((mouseY.toFloat() - this.parent.y) / this.parent.height) * this.maxScrollY)
    }

    fun tryClickScrollbar(mouseX: Double, mouseY: Double): Boolean {
        if (scrollbarYHeight >= this.parent.height && scrollbarXWidth >= this.parent.width)
            return false

        // scrollbar Y
        if (mouseX >= this.parent.x + this.parent.width - 4 && mouseX <= this.parent.x + this.parent.width) {
            val scrollYOffset = (this.scrollY / this.maxScrollY) * (this.parent.height - scrollbarYHeight)

            if (mouseY >= this.parent.y + scrollYOffset && mouseY <= this.parent.y + scrollbarYHeight + scrollYOffset) {
                // drag
                this.clickedThumbY = true
            } else {
                // skip
                this.scrollY = Math.clamp(0f, this.maxScrollY, ((mouseY.toFloat() - this.parent.y) / this.parent.height) * this.maxScrollY)
            }

            return true
        }

        // scrollbar X
        if (mouseY >= this.parent.y + this.parent.height - 4 && mouseY <= this.parent.y + this.parent.height) {
            val scrollXOffset = (this.scrollX / this.maxScrollX) * (this.parent.width - scrollbarXWidth)

            if (mouseX >= this.parent.x + scrollXOffset && mouseY <= this.parent.x + scrollbarXWidth + scrollXOffset) {
                // drag
                this.clickedThumbX = true
            } else {
                // skip
                this.scrollX = Math.clamp(0f, this.maxScrollX, ((mouseX.toFloat() - this.parent.x) / this.parent.width) * this.maxScrollX)
            }

            return true
        }

        return false
    }

    fun tryReleaseScrollbar(mouseX: Double, mouseY: Double): Boolean {
        var wasModified = false
        if (this.clickedThumbX) {
            this.clickedThumbX = false
            wasModified = true
        }

        if (this.clickedThumbY) {
            this.clickedThumbY = false
            wasModified = true
        }

        return wasModified
    }

    fun scroll(x: Double, y: Double) {
        this.scrollX = Math.clamp(0f, this.maxScrollX, this.scrollX - (x.toFloat() * SCROLL_MULTIPLIER))
        this.scrollY = Math.clamp(0f, this.maxScrollY, this.scrollY - (y.toFloat() * SCROLL_MULTIPLIER))
    }

    companion object {
        const val SCROLL_MULTIPLIER = 15
    }
}
