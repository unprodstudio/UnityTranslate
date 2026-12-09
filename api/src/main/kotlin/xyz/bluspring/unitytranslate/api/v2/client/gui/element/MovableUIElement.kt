package xyz.bluspring.unitytranslate.api.v2.client.gui.element

import xyz.bluspring.unitytranslate.api.v2.client.gui.UIElement
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.util.ScreenRectangle

class MovableUIElement<T : UIElement>(val wrapped: T) : UIElement() {
    var x = 0
    var y = 0

    override fun bounds(screenWidth: Int, screenHeight: Int): ScreenRectangle
        = this.wrapped.getBounds(screenWidth, screenHeight).offset(x, y)

    override fun keyPressed(key: Int, scanCode: Int, modifiers: Int): Boolean {
        return this.wrapped.keyPressed(key, scanCode, modifiers)
    }

    override fun charTyped(codepoint: Int): Boolean {
        return this.wrapped.charTyped(codepoint)
    }

    override fun init(width: Int, height: Int) {
        this.wrapped.setup(width, height)
    }

    override fun keyReleased(key: Int, scanCode: Int, modifiers: Int): Boolean {
        return this.wrapped.keyReleased(key, scanCode, modifiers)
    }

    override fun submit(graphics: UIGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        graphics.pushMatrix()
        graphics.translate(this.x.toFloat(), this.y.toFloat())
        this.wrapped.submit(graphics, partialTick, mouseX, mouseY)
        graphics.popMatrix()
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        return this.wrapped.mouseClicked(mouseX - this.x, mouseY - this.y, button)
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        return this.wrapped.mouseReleased(mouseX - this.x, mouseY - this.y, button)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        return this.wrapped.mouseScrolled(mouseX - this.x, mouseY - this.y, scrollX, scrollY)
    }

    override fun tick() {
        this.wrapped.tick()
    }
}
