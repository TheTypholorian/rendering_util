package net.typho.rendering_util.util

enum class Anchor(
    @JvmField
    val x: Int,
    @JvmField
    val y: Int
) {
    BOTTOM_LEFT(-1, -1),
    BOTTOM_MIDDLE(0, -1),
    BOTTOM_RIGHT(1, -1),
    MIDDLE_LEFT(-1, 0),
    MIDDLE(0, 0),
    MIDDLE_RIGHT(1, 0),
    TOP_LEFT(-1, 1),
    TOP_MIDDLE(0, 1),
    TOP_RIGHT(1, 1);

    @JvmField
    val xMul = x.toFloat() / 2 + 0.5f
    @JvmField
    val yMul = y.toFloat() / 2 + 0.5f

    infix fun of(rect: GuiRect) = RelativePosition(this, rect, GuiPoint.zero)

    infix fun of(size: GuiDimension) = of(GuiRect.Size(size))

    fun getPadding(padding: GuiPoint) = padding.times(x, y)

    fun getPosition(rect: GuiRect) = GuiPoint.Impl((rect.minX + rect.width * xMul).toInt(), (rect.minY + rect.height * yMul).toInt())
}