package xyz.bluspring.unitytranslate.api.v2.client.gui.element

import xyz.bluspring.unitytranslate.api.v2.client.gui.UIElement
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.gui.element.scroll.ScrollHandler
import xyz.bluspring.unitytranslate.api.v2.client.gui.element.scroll.ScrollableElement
import xyz.bluspring.unitytranslate.api.v2.client.util.ScreenRectangle

open class ScrollableUIElement(
    override val x: Float, override val y: Float,
    override val width: Float, override val height: Float
) : UIElement(), ScrollableElement {
    override val scrollHandler = ScrollHandler(this)

    override val maxScrollX: Float
        get() {
            return this.children.maxOf { it.bounds().right.toFloat() } - this.width
        }

    override val maxScrollY: Float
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
        graphics.enableScissor(0, 0, this.width.toInt(), this.height.toInt())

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

        this.scrollHandler.scroll(scrollX, scrollY)

        return true
    }
}
