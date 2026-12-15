package net.typho.rendering_util.util

import org.joml.Vector2i
import org.joml.Vector2ic

@Suppress("ConvertTwoComparisonsToRangeCheck")
abstract class GuiDimension : Collection<GuiPoint> {
    abstract val width: Int
    abstract val height: Int
    override val size: Int
        get() = width * height

    override fun contains(element: GuiPoint) = contains(element.x, element.y)

    override fun containsAll(elements: Collection<GuiPoint>) = elements.all { contains(it) }

    override fun isEmpty() = width == 0 && height == 0

    override fun iterator(): Iterator<GuiPoint> {
        TODO("Not yet implemented")
    }

    fun contains(x: Int, y: Int): Boolean {
        return x >= 0 && x <= width && y >= 0 && y <= height
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GuiDimension) return false

        if (width != other.width) return false
        if (height != other.height) return false

        return true
    }

    override fun hashCode(): Int {
        var result = width
        result = 31 * result + height
        return result
    }

    class Impl(
        override var width: Int,
        override var height: Int
    ) : GuiDimension() {
        constructor(v: Int) : this(v, v)
    }

    class Vec(
        @JvmField
        val vector: Vector2i
    ) : GuiDimension() {
        override val width: Int
            get() = vector.x
        override val height: Int
            get() = vector.y

        constructor(vector: Vector2ic) : this(Vector2i(vector))
    }
}