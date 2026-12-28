package net.typho.rendering_util.util

import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.gui.GuiSize

data class ElementOffset(
    @JvmField
    val drag: Anchor,
    @JvmField
    val to: RelativePosition
) {
    fun getOffset(origin: Anchor, bounds: GuiSize): GuiPoint {
        return origin.getPosition(bounds) - drag.getPosition(bounds) + to.pos
    }
}