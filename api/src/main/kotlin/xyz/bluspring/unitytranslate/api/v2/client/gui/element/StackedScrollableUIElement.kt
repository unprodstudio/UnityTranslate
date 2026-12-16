package xyz.bluspring.unitytranslate.api.v2.client.gui.element

import xyz.bluspring.unitytranslate.api.v2.client.InputValue
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIElement
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.gui.element.scroll.ScrollHandler
import xyz.bluspring.unitytranslate.api.v2.client.gui.element.scroll.ScrollableElement
import xyz.bluspring.unitytranslate.api.v2.client.util.ScreenRectangle

open class StackedScrollableUIElement(
    override val x: Float, override val y: Float, override val width: Float, override val height: Float,
    val ySpacing: Float, private val elements: Collection<UIElement>
) : UIElement(), ScrollableElement {
    override val scrollHandler = ScrollHandler(this)

    override val maxScrollX: Float
        get() {
            return this.children.maxOf { it.bounds().right.toFloat() } - this.x - this.width
        }

    override val maxScrollY: Float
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
        graphics.enableScissor(this.x.toInt(), this.y.toInt(), this.width.toInt(), this.height.toInt())

        graphics.pushMatrix()
        graphics.translate(this.x, this.y)
        graphics.translate(-scrollX, -scrollY)

        var yOffset = 0f
        for (element in this.children) {
            graphics.pushMatrix()
            graphics.translate(0f, yOffset)

            element.submit(graphics, partialTick, mouseX + scrollX.toInt() - this.x.toInt(), mouseY - yOffset.toInt() + scrollY.toInt() - this.y.toInt())
            yOffset += element.bounds().height + this.ySpacing

            graphics.popMatrix()
        }

        graphics.popMatrix()

        this.scrollHandler.submitScrollbar(graphics, partialTick, mouseX, mouseY)

        graphics.disableScissor()
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (button == InputValue.MOUSE_BUTTON_LEFT.asPlatform && this.scrollHandler.tryClickScrollbar(mouseX, mouseY)) {
            return true
        }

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
        if (button == InputValue.MOUSE_BUTTON_LEFT.asPlatform && this.scrollHandler.tryReleaseScrollbar(mouseX, mouseY)) {
            return true
        }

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
        val mouseX = mouseX + this.scrollX - this.x
        var mouseY = mouseY + this.scrollY - this.y

        for (element in this.children) {
            if (element.mouseScrolled(mouseX, mouseY, scrollX, scrollY))
                return true

            mouseY -= element.bounds().height + this.ySpacing
        }

        this.scrollHandler.scroll(scrollX, scrollY)

        return true
    }
}
