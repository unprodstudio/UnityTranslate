package xyz.bluspring.unitytranslate.api.v2.client.gui.element

import org.joml.Math
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIElement
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.util.ScreenRectangle

open class StackedScrollableUIElement(
    val x: Int, val y: Int, val width: Int, val height: Int,
    val ySpacing: Float, private val elements: Collection<UIElement>
) : UIElement() {
    private var scrollX = 0f
    private var scrollY = 0f

    private val maxScrollX: Float
        get() {
            return this.children.maxOf { it.bounds().right.toFloat() } - this.width
        }

    private val maxScrollY: Float
        get() {
            return this.children.sumOf { it.bounds().height.toDouble() }.toFloat()
        }

    override fun init(width: Int, height: Int) {
        super.init(width, height)

        for (element in elements) {
            this.addChild(element)
        }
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
        graphics.translate(this.x.toFloat(), this.y.toFloat())
        graphics.translate(-scrollX, -scrollY)

        var yOffset = 0f
        for (element in this.children) {
            graphics.pushMatrix()
            graphics.translate(0f, yOffset)

            element.submit(graphics, partialTick, mouseX + scrollX.toInt() - this.x, mouseY - yOffset.toInt() + scrollY.toInt() - this.y)
            yOffset += element.bounds().height + this.ySpacing

            graphics.popMatrix()
        }

        graphics.popMatrix()
        graphics.disableScissor()
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        val mouseX = mouseX + scrollX - this.x
        var mouseY = mouseY + scrollY - this.y

        for (element in this.children) {
            if (element.mouseClicked(mouseX, mouseY, button))
                return true

            mouseY -= element.bounds().height + this.ySpacing
        }

        return false
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        val mouseX = mouseX + scrollX - this.x
        var mouseY = mouseY + scrollY - this.y

        for (element in this.children) {
            if (element.mouseReleased(mouseX, mouseY, button))
                return true

            mouseY -= element.bounds().height + this.ySpacing
        }

        return false
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        val mouseX = mouseX + scrollX - this.x
        var mouseY = mouseY + scrollY - this.y

        for (element in this.children) {
            if (element.mouseScrolled(mouseX, mouseY, scrollX, scrollY))
                return true

            mouseY -= element.bounds().height + this.ySpacing
        }

        this.scrollX = Math.clamp(0f, this.maxScrollX, this.scrollX - (scrollX.toFloat() * ScrollableUIElement.SCROLL_MULTIPLIER))
        this.scrollY = Math.clamp(0f, this.maxScrollY, this.scrollY - (scrollY.toFloat() * ScrollableUIElement.SCROLL_MULTIPLIER))

        return true
    }
}
