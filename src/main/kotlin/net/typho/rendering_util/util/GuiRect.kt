package net.typho.rendering_util.util

import kotlin.math.max
import kotlin.math.min

@Suppress("ConvertTwoComparisonsToRangeCheck")
abstract class GuiRect {
    abstract val minX: Int
    abstract val minY: Int
    open val maxX: Int
        get() = minX + width
    open val maxY: Int
        get() = minY + height
    open val width: Int
        get() = maxX - minX
    open val height: Int
        get() = maxY - minY
    open val area: Int
        get() = width * height
    open val perimeter: Int
        get() = width * 2 + height * 2
    open val pos: GuiPoint
        get() = GuiPoint.Impl(minX, minY)
    open val size: GuiSize
        get() = GuiSize.Impl(width, height)

    fun isEmpty() = width == 0 && height == 0

    operator fun contains(element: GuiPoint) = contains(element.x, element.y)

    fun contains(x: Int, y: Int): Boolean {
        return x >= minX && x <= maxX && y >= minY && y <= maxY
    }

    fun intersects(rect: GuiRect) = intersects(rect.minX, rect.minY, rect.maxX, rect.maxY)

    fun intersects(minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean {
        return this.minX < maxX && this.maxX > minX && this.minY < maxY && this.maxY > minY
    }

    fun intersectsInclusive(rect: GuiRect) = intersectsInclusive(rect.minX, rect.minY, rect.maxX, rect.maxY)

    fun intersectsInclusive(minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean {
        return this.minX <= maxX && this.maxX >= minX && this.minY <= maxY && this.maxY >= minY
    }

    operator fun plus(offset: GuiPoint) = plus(offset.x, offset.y)

    fun plus(x: Int, y: Int) = PosSize(minX + x, minY + y, width, height)

    operator fun minus(offset: GuiPoint) = minus(offset.x, offset.y)

    fun minus(x: Int, y: Int) = PosSize(minX - x, minY - y, width, height)

    fun shrink(v: Int) = shrink(v, v)

    fun shrink(x: Int, y: Int) = MinMax(minX + x, minY + y, maxX - x, maxY - y)

    fun intersection(rect: GuiRect) = intersection(rect.minX, rect.minY, rect.maxX, rect.maxY)

    fun intersection(minX: Int, minY: Int, maxX: Int, maxY: Int): GuiRect {
        return MinMax(
            if (this.minX < minX) minX else this.minX,
            if (this.minY < minY) minY else this.minY,
            if (this.maxX > maxX) maxX else this.maxX,
            if (this.maxY > maxY) maxY else this.maxY
        )
    }

    fun union(rect: GuiRect) = union(rect.minX, rect.minY, rect.maxX, rect.maxY)

    fun union(minX: Int, minY: Int, maxX: Int, maxY: Int): GuiRect {
        return MinMax(
            min(this.minX, minX),
            min(this.minY, minY),
            max(this.maxX, maxX),
            max(this.maxY, maxY)
        )
    }

    fun union(point: GuiPoint) = union(point.x, point.y)

    fun union(x: Int, y: Int): GuiRect {
        return MinMax(
            min(minX, x),
            min(minY, y),
            max(maxX, x),
            max(maxY, y)
        )
    }

    fun offset(point: GuiPoint) = offset(point.x, point.y)

    fun offset(x: Int, y: Int): GuiRect {
        return MinMax(minX + x, minY + y, maxX + x, maxY + y)
    }

    fun equalsMinMax(minX: Int, minY: Int, width: Int, height: Int): Boolean {
        return this.minX == minX && this.minY == minY && this.width == width && this.height == height
    }

    fun equalsPosSize(minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean {
        return this.minX == minX && this.minY == minY && this.maxX == maxX && this.maxY == maxY
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GuiRect) return false

        if (minX != other.minX) return false
        if (minY != other.minY) return false
        if (width != other.width) return false
        if (height != other.height) return false

        return true
    }

    override fun hashCode(): Int {
        var result = minX
        result = 31 * result + minY
        result = 31 * result + width
        result = 31 * result + height
        return result
    }

    override fun toString(): String {
        return "GuiRect(x=$minX, y=$minY, width=$width, height=$height)"
    }

    class MinMax(
        override var minX: Int,
        override var minY: Int,
        override var maxX: Int,
        override var maxY: Int
    ) : GuiRect() {
        constructor() : this(0, 0, 0, 0)

        constructor(min: GuiPoint, max: GuiPoint) : this(min.x, min.y, max.x, max.y)

        constructor(other: GuiRect) : this(other.minX, other.minY, other.maxX, other.maxY)

        fun set(rect: GuiRect) {
            minX = rect.minX
            minY = rect.minY
            maxX = rect.maxX
            maxY = rect.maxY
        }
    }

    class PosSize(
        override var minX: Int,
        override var minY: Int,
        override var width: Int,
        override var height: Int
    ) : GuiRect() {
        constructor() : this(0, 0, 0, 0)

        constructor(pos: GuiPoint, size: GuiSize) : this(pos.x, pos.y, size.width, size.height)

        constructor(other: GuiRect) : this(other.minX, other.minY, other.width, other.height)

        fun set(rect: GuiRect) {
            minX = rect.minX
            minY = rect.minY
            width = rect.width
            height = rect.height
        }
    }

    class Size(
        override var width: Int,
        override var height: Int
    ) : GuiRect() {
        override val minX: Int
            get() = 0
        override val minY: Int
            get() = 0
        override val maxX: Int
            get() = width
        override val maxY: Int
            get() = height

        constructor() : this(0, 0)

        constructor(size: GuiSize) : this(size.width, size.height)

        fun set(rect: Size) {
            width = rect.width
            height = rect.height
        }

        fun set(size: GuiSize) {
            width = size.width
            height = size.height
        }
    }
}