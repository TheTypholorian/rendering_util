package net.typho.rendering_util.util

data class ElementOffset(
    @JvmField
    val drag: Anchor,
    @JvmField
    val to: RelativePosition,
    @JvmField
    val offset: GuiPoint
) {
    fun getOffset(origin: Anchor, bounds: GuiRect): GuiPoint {
        return origin.getPosition(bounds - drag.getPosition(bounds) + to.pos)
    }

    fun offset(offset: GuiPoint) = copy(offset = this.offset + offset)
}