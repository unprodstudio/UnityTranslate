package xyz.bluspring.unitytranslate.api.v2.client.gui.element

import xyz.bluspring.unitytranslate.api.v2.UnityTranslateApi
import xyz.bluspring.unitytranslate.api.v2.client.InputValue
import xyz.bluspring.unitytranslate.api.v2.client.InputValue.Companion.eq
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIElement
import xyz.bluspring.unitytranslate.api.v2.client.gui.UIGraphics
import xyz.bluspring.unitytranslate.api.v2.client.gui.font.FontReference
import xyz.bluspring.unitytranslate.api.v2.client.theme.ThemeConfig
import xyz.bluspring.unitytranslate.api.v2.client.util.ScreenRectangle
import xyz.bluspring.unitytranslate.api.v2.display.text.TextComponent
import xyz.bluspring.unitytranslate.api.v2.util.ARGBHelper.withAlpha

open class UIButton(
    private val x: Float,
    private val y: Float,
    val width: Float, val height: Float,

    private val text: TextComponent,
    private val font: FontReference,

    private val dropShadow: Boolean = true,
    plainColor: Int = ThemeConfig.plainButton,
    protected val hoverColor: Int = ThemeConfig.plainButtonHover,
    protected val disabledColor: Int = ThemeConfig.plainButtonDisabled,

    private val onClick: () -> Unit,
) : UIElement(), FocusableUIElement {
    override var isFocused: Boolean = false
    var isDisabled = false

    var color: Int = plainColor
        get() {
            return if (this.isDisabled)
                this.disabledColor
            else if (this.isFocused)
                this.hoverColor
            else
                field
        }

    override fun bounds(screenWidth: Int, screenHeight: Int): ScreenRectangle {
        return ScreenRectangle(this.x.toInt(), this.y.toInt(), this.width.toInt(), this.height.toInt())
    }

    override fun submit(graphics: UIGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        val bounds = this.getBounds(graphics.width, graphics.height)
        val isHovered = bounds.containsPoint(mouseX, mouseY)

        graphics.fill(this.x, this.y, this.x + this.width, this.y + this.height, 0.withAlpha(127))
        val split = this.font.split(this.text, this.width.toInt())
        val textHeight = (this.font.lineHeight - 1) * split.size

        for ((index, text) in split.withIndex()) {
            graphics.centeredText(this.font, text, this.x + (this.width / 2f), this.y + (this.height / 2f - (textHeight / 2f)) + (index * this.font.lineHeight), this.color, this.dropShadow)
        }

        super.submit(graphics, partialTick, mouseX, mouseY)

        this.isFocused = isHovered
//        graphics.outline(bounds.left.toFloat(), bounds.top.toFloat(), bounds.right.toFloat(), bounds.bottom.toFloat(), 1f, -1)
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (this.bounds().containsPoint(mouseX.toInt(), mouseY.toInt())) {
            if (button eq InputValue.MOUSE_BUTTON_LEFT && !this.isDisabled) {
                UnityTranslateApi.instance.client.playClickSound()
                this.onClick()
                return true
            }
        }

        return super.mouseClicked(mouseX, mouseY, button)
    }
}
