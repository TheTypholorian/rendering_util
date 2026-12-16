package net.typho.rendering_util.util

data class RelativePosition(
    @JvmField
    val anchor: Anchor,
    @JvmField
    val of: GuiRect,
    @JvmField
    val padding: GuiPoint
) {
    val pos: GuiPoint
        get() = anchor.getPosition(of) + anchor.getPadding(padding)

    infix fun padding(offset: GuiPoint) = copy(padding = this.padding + offset)

    infix fun padding(offset: Int) = padding(GuiPoint.Impl(offset, offset))

    infix fun moves(anchor: Anchor) = ElementOffset(anchor, this, GuiPoint.zero)
}