package net.typho.rendering_util.util

import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.gui.GuiRect

data class RelativePosition(
    @JvmField
    val anchor: Anchor,
    @JvmField
    val of: GuiRect,
    @JvmField
    val padding: GuiPoint
) {
    val pos: GuiPoint
        get() = anchor.getPosition(of.size) + of.pos + anchor.getPadding(padding)

    infix fun padding(offset: GuiPoint) = copy(padding = this.padding + offset)

    infix fun padding(offset: Int) = padding(GuiPoint.Impl(offset, offset))

    infix fun moves(anchor: Anchor) = ElementOffset(anchor, this)
}