package net.typho.rendering_util.util

import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.gui.GuiRect
import net.typho.standard_util.gui.GuiSize

enum class Anchor(
    @JvmField
    val x: Int,
    @JvmField
    val y: Int
) {
    TOP_LEFT(-1, -1),
    TOP_MIDDLE(0, -1),
    TOP_RIGHT(1, -1),
    MIDDLE_LEFT(-1, 0),
    MIDDLE(0, 0),
    MIDDLE_RIGHT(1, 0),
    BOTTOM_LEFT(-1, 1),
    BOTTOM_MIDDLE(0, 1),
    BOTTOM_RIGHT(1, 1);

    @JvmField
    val xMul = x.toFloat() / 2 + 0.5f
    @JvmField
    val yMul = y.toFloat() / 2 + 0.5f

    infix fun of(rect: GuiRect) = RelativePosition(this, rect, GuiPoint.zero)

    infix fun of(size: GuiSize) = of(GuiRect.Size(size))

    fun getPadding(padding: GuiPoint) = padding.times(x, y)

    fun getPosition(size: GuiSize) = GuiPoint.Impl((size.width * xMul).toInt(), (size.height * yMul).toInt())
}