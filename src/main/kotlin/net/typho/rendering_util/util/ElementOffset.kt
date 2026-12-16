package net.typho.rendering_util.util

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