package xyz.bluspring.unitytranslate.api.v2.client.gui.element.scroll

import org.joml.Math
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.theme.ThemeConfig
import xyz.bluspring.unitytranslate.api.v2.config.ColorConfig

class ScrollHandler(
    private val parent: ScrollableElement,
    private val enableScrollX: Boolean = true,
    private val enableScrollY: Boolean = true,
) {
    var scrollX: Float = 0f
        private set
    var scrollY: Float = 0f
        private set

    val maxScrollX: Float
        get() = this.parent.maxScrollX
    val maxScrollY: Float
        get() = this.parent.maxScrollY

    private var clickedThumbX: Double? = null
    private var clickedThumbY: Double? = null

    val scrollbarXWidth: Float
        get() = this.parent.width * (this.parent.width / (this.parent.width + this.maxScrollX))

    val scrollbarYHeight: Float
        get() = this.parent.height * (this.parent.height / (this.parent.height + this.maxScrollY))

    private val scrollbarSize: Float = 3f

    fun scrollX(xPos: Float) {
        if (!this.enableScrollX)
            return

        this.scrollX = Math.clamp(0f, this.maxScrollX, xPos)
    }

    fun scrollY(yPos: Float) {
        if (!this.enableScrollY)
            return

        this.scrollY = Math.clamp(0f, this.maxScrollY, yPos)
    }

    fun submitScrollbar(graphics: UIGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        if (this.enableScrollY && scrollbarYHeight < this.parent.height) {
            val scrollYOffset = (this.scrollY / this.maxScrollY) * (this.parent.height - scrollbarYHeight)

            graphics.fill(this.parent.x + this.parent.width - this.scrollbarSize, this.parent.y.toFloat(), this.parent.x + this.parent.width.toFloat(), this.parent.y + this.parent.height.toFloat(), ColorConfig.separateMatrix(ThemeConfig.scrollbarBackground))
            graphics.fill(this.parent.x + this.parent.width - this.scrollbarSize, this.parent.y.toFloat() + scrollYOffset, this.parent.x + this.parent.width.toFloat(), this.parent.y + scrollbarYHeight + scrollYOffset, ColorConfig.separateMatrix(ThemeConfig.scrollbar))
        }

        if (this.enableScrollX && scrollbarXWidth < this.parent.width) {
            val scrollXOffset = (this.scrollX / this.maxScrollX) * (this.parent.width - scrollbarXWidth)

            graphics.fill(this.parent.x.toFloat(), this.parent.y + this.parent.height - this.scrollbarSize, this.parent.x + this.parent.width.toFloat(), this.parent.y + this.parent.height.toFloat(), ColorConfig.separateMatrix(ThemeConfig.scrollbarBackground))
            graphics.fill(this.parent.x.toFloat() + scrollXOffset, this.parent.y + this.parent.height - this.scrollbarSize, this.parent.x + this.scrollbarXWidth + scrollXOffset, this.parent.y + this.parent.height.toFloat(), ColorConfig.separateMatrix(ThemeConfig.scrollbar))
        }

        if (this.clickedThumbX != null) {
            val delta = (mouseX - this.clickedThumbX!!).toFloat() * 2
            this.clickedThumbX = mouseX.toDouble()
            this.scrollX(this.scrollX + delta)
        }

        if (this.clickedThumbY != null) {
            val delta = (mouseY - this.clickedThumbY!!).toFloat() * 2
            this.clickedThumbY = mouseY.toDouble()
            this.scrollY(this.scrollY + delta)
        }
    }

    fun tryClickScrollbar(mouseX: Double, mouseY: Double): Boolean {
        // scrollbar Y
        if (this.enableScrollY && scrollbarYHeight >= this.parent.height
            && mouseX >= this.parent.x + this.parent.width - 4 && mouseX <= this.parent.x + this.parent.width) {
            val scrollYOffset = (this.scrollY / this.maxScrollY) * (this.parent.height - scrollbarYHeight)

            if (mouseY >= this.parent.y + scrollYOffset && mouseY <= this.parent.y + scrollbarYHeight + scrollYOffset) {
                // drag
                this.clickedThumbY = mouseY
            } else {
                // skip
                this.scrollY(((mouseY.toFloat() - this.parent.y) / this.parent.height) * this.maxScrollY)
            }

            return true
        }

        // scrollbar X
        if (this.enableScrollX && scrollbarXWidth >= this.parent.width
            && mouseY >= this.parent.y + this.parent.height - 4 && mouseY <= this.parent.y + this.parent.height) {
            val scrollXOffset = (this.scrollX / this.maxScrollX) * (this.parent.width - scrollbarXWidth)

            if (mouseX >= this.parent.x + scrollXOffset && mouseX <= this.parent.x + scrollbarXWidth + scrollXOffset) {
                // drag
                this.clickedThumbX = mouseX
            } else {
                // skip
                this.scrollX(((mouseX.toFloat() - this.parent.x) / this.parent.width) * this.maxScrollX)
            }

            return true
        }

        return false
    }

    fun tryReleaseScrollbar(mouseX: Double, mouseY: Double): Boolean {
        var wasModified = false
        if (this.clickedThumbX != null) {
            this.clickedThumbX = null
            wasModified = true
        }

        if (this.clickedThumbY != null) {
            this.clickedThumbY = null
            wasModified = true
        }

        return wasModified
    }

    fun scroll(x: Double, y: Double) {
        this.scrollX(this.scrollX - (x.toFloat() * SCROLL_MULTIPLIER))
        this.scrollY(this.scrollY - (y.toFloat() * SCROLL_MULTIPLIER))
    }

    companion object {
        const val SCROLL_MULTIPLIER = 15
    }
}
