package net.typho.rendering_util.util

import org.joml.Vector2i
import org.joml.Vector2ic

abstract class GuiPoint {
    companion object {
        @JvmField
        val zero: GuiPoint = Impl(0)
        @JvmField
        val one: GuiPoint = Impl(1)
    }

    abstract val x: Int
    abstract val y: Int

    fun toVector2i() = Vector2i(x, y)

    operator fun plus(other: GuiPoint) = plus(other.x, other.y)

    operator fun plus(v: Int) = plus(v, v)

    fun plus(x: Int, y: Int) = Impl(this.x + x, this.y + y)

    operator fun minus(other: GuiPoint) = minus(other.x, other.y)

    operator fun minus(v: Int) = minus(v, v)

    fun minus(x: Int, y: Int) = Impl(this.x - x, this.y - y)

    operator fun times(other: GuiPoint) = times(other.x, other.y)

    operator fun times(v: Int) = times(v, v)

    fun times(x: Int, y: Int) = Impl(this.x * x, this.y * y)

    operator fun unaryMinus() = Impl(-x, -y)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GuiPoint) return false

        if (x != other.x) return false
        if (y != other.y) return false

        return true
    }

    override fun hashCode(): Int {
        var result = x
        result = 31 * result + y
        return result
    }

    override fun toString(): String {
        return "GuiPoint(x=$x, y=$y)"
    }

    class Impl(
        override var x: Int,
        override var y: Int
    ) : GuiPoint() {
        constructor(v: Int) : this(v, v)

        constructor(other: GuiPoint) : this(other.x, other.y)
    }

    class Vec(
        @JvmField
        val vector: Vector2i
    ) : GuiPoint() {
        override val x: Int
            get() = vector.x
        override val y: Int
            get() = vector.y

        constructor(vector: Vector2ic) : this(Vector2i(vector))
    }
}