package xyz.bluspring.unitytranslate.api.v2.client.gui.element

import org.joml.Math
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIElement
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.util.ScreenRectangle

open class ScrollableUIElement(
    val x: Int, val y: Int, val width: Int, val height: Int
) : UIElement() {
    companion object {
        const val SCROLL_MULTIPLIER = 15
    }

    private var scrollX = 0f
    private var scrollY = 0f

    private val maxScrollX: Float
        get() {
            return this.children.maxOf { it.bounds().right.toFloat() } - this.width
        }

    private val maxScrollY: Float
        get() {
            return this.children.maxOf { it.bounds().bottom.toFloat() } - this.height
        }

    override fun bounds(
        screenWidth: Int,
        screenHeight: Int
    ): ScreenRectangle {
        return ScreenRectangle(this.x, this.y, this.width, this.height)
    }

    override fun submit(graphics: UIGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        graphics.enableScissor(this.x, this.y, this.width, this.height)

        graphics.pushMatrix()
        graphics.translate(-scrollX, -scrollY)
        super.submit(graphics, partialTick, mouseX + scrollX.toInt(), mouseY + scrollY.toInt())
        graphics.popMatrix()

        graphics.disableScissor()
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        return super.mouseClicked(mouseX + scrollX, mouseY + scrollY, button)
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        return super.mouseReleased(mouseX + scrollX, mouseY + scrollY, button)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        for (element in this.children) {
            if (element.mouseScrolled(mouseX + this.scrollX, mouseY + this.scrollY, scrollX, scrollY))
                return true
        }

        this.scrollX = Math.clamp(this.scrollX - (scrollX.toFloat() * 5), 0f, this.maxScrollX)
        this.scrollY = Math.clamp(this.scrollY - (scrollY.toFloat() * 5), 0f, this.maxScrollY)

        return true
    }
}
