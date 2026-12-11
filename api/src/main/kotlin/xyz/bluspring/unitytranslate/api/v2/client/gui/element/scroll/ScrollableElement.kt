package xyz.bluspring.unitytranslate.api.v2.client.gui.element.scroll

import xyz.bluspring.unitytranslate.api.v2.client.gui.element.BoundableUIElement

interface ScrollableElement : BoundableUIElement {
    val scrollHandler: ScrollHandler

    val maxScrollX: Float
    val maxScrollY: Float

    val scrollX: Float
        get() = this.scrollHandler.scrollX

    val scrollY: Float
        get() = this.scrollHandler.scrollY
}
