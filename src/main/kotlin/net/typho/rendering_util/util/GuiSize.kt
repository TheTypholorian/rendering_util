package net.typho.rendering_util.util

import org.joml.Vector2i
import org.joml.Vector2ic

@Suppress("ConvertTwoComparisonsToRangeCheck")
abstract class GuiSize {
    abstract val width: Int
    abstract val height: Int
    open val area: Int
        get() = width * height

    fun toVector2i() = Vector2i(width, height)

    operator fun contains(element: GuiPoint) = contains(element.x, element.y)

    fun contains(x: Int, y: Int): Boolean {
        return x >= 0 && x <= width && y >= 0 && y <= height
    }

    operator fun plus(point: GuiPoint) = GuiRect.PosSize(point, this)

    fun plus(x: Int, y: Int) = GuiRect.PosSize(x, y, width, height)

    operator fun minus(point: GuiPoint) = GuiRect.PosSize(-point, this)

    fun minus(x: Int, y: Int) = GuiRect.PosSize(-x, -y, width, height)

    fun atZero() = GuiRect.Size(this)

    fun isEmpty() = width == 0 && height == 0

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GuiSize) return false

        if (width != other.width) return false
        if (height != other.height) return false

        return true
    }

    override fun hashCode(): Int {
        var result = width
        result = 31 * result + height
        return result
    }

    override fun toString(): String {
        return "GuiSize(width=$width, height=$height)"
    }

    class Impl(
        override var width: Int,
        override var height: Int
    ) : GuiSize() {
        constructor(v: Int) : this(v, v)
    }

    class Vec(
        @JvmField
        val vector: Vector2i
    ) : GuiSize() {
        override val width: Int
            get() = vector.x
        override val height: Int
            get() = vector.y

        constructor(vector: Vector2ic) : this(Vector2i(vector))
    }
}