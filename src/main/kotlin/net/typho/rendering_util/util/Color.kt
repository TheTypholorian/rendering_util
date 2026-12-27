package net.typho.rendering_util.util

import org.joml.*
import java.nio.ByteBuffer

abstract class Color {
    companion object {
        @JvmField
        val white: Color = Cached(FromAWT(java.awt.Color.white))
        @JvmField
        val lightGray: Color = Cached(FromAWT(java.awt.Color.lightGray))
        @JvmField
        val gray: Color = Cached(FromAWT(java.awt.Color.gray))
        @JvmField
        val darkGray: Color = Cached(FromAWT(java.awt.Color.darkGray))
        @JvmField
        val black: Color = Cached(FromAWT(java.awt.Color.black))

        @JvmField
        val red: Color = Cached(FromAWT(java.awt.Color.red))
        @JvmField
        val orange: Color = Cached(FromAWT(java.awt.Color.orange))
        @JvmField
        val yellow: Color = Cached(FromAWT(java.awt.Color.yellow))
        @JvmField
        val green: Color = Cached(FromAWT(java.awt.Color.green))
        @JvmField
        val cyan: Color = Cached(FromAWT(java.awt.Color.cyan))
        @JvmField
        val blue: Color = Cached(FromAWT(java.awt.Color.blue))
        @JvmField
        val magenta: Color = Cached(FromAWT(java.awt.Color.magenta))
        @JvmField
        val pink: Color = Cached(FromAWT(java.awt.Color.pink))

        @JvmField
        val empty: Color = Cached(PackedRGBA(0))
    }

    open val red: Int
        get() = (redF * 255).toInt()
    open val green: Int
        get() = (greenF * 255).toInt()
    open val blue: Int
        get() = (blueF * 255).toInt()
    open val alpha: Int
        get() = (alphaF * 255).toInt()

    open val redF: Float
        get() = red / 255f
    open val greenF: Float
        get() = green / 255f
    open val blueF: Float
        get() = blue / 255f
    open val alphaF: Float
        get() = alpha / 255f

    open val packedRGBA: Int
        get() = (red shl 24) or (green shl 16) or (blue shl 8) or alpha
    open val packedARGB: Int
        get() = (alpha shl 24) or (red shl 16) or (green shl 8) or blue
    open val packedBGRA: Int
        get() = (blue shl 24) or (green shl 16) or (red shl 8) or alpha
    open val packedABGR: Int
        get() = (alpha shl 24) or (blue shl 16) or (green shl 8) or red
    open val packedRGB: Int
        get() = (red shl 16) or (green shl 8) or blue
    open val packedBGR: Int
        get() = (blue shl 16) or (green shl 8) or red

    open val vecRGBA: Vector4ic
        get() = Vector4i(red, green, blue, alpha)
    open val vecARGB: Vector4ic
        get() = Vector4i(alpha, red, green, blue)
    open val vecBGRA: Vector4ic
        get() = Vector4i(blue, green, red, alpha)
    open val vecABGR: Vector4ic
        get() = Vector4i(alpha, blue, green, red)
    open val vecRGB: Vector3ic
        get() = Vector3i(red, green, blue)
    open val vecBGR: Vector3ic
        get() = Vector3i(blue, green, red)

    open val vecRGBAF: Vector4fc
        get() = Vector4f(redF, greenF, blueF, alphaF)
    open val vecARGBF: Vector4fc
        get() = Vector4f(alphaF, redF, greenF, blueF)
    open val vecBGRAF: Vector4fc
        get() = Vector4f(blueF, greenF, redF, alphaF)
    open val vecABGRF: Vector4fc
        get() = Vector4f(alphaF, blueF, greenF, redF)
    open val vecRGBF: Vector3fc
        get() = Vector3f(redF, greenF, blueF)
    open val vecBGRF: Vector3fc
        get() = Vector3f(blueF, greenF, redF)

    open fun putRGBA(buffer: ByteBuffer, index: Int) {
        buffer.putPackedInt(index, packedRGBA)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Color) return false

        if (packedARGB != other.packedARGB) return false

        return true
    }

    override fun hashCode(): Int {
        return packedARGB
    }

    override fun toString(): String {
        return "#${packedARGB.toHexString()}"
    }

    class FromAWT(
        @JvmField
        var color: java.awt.Color
    ) : Color() {
        override val red: Int
            get() = color.red
        override val green: Int
            get() = color.green
        override val blue: Int
            get() = color.blue
        override val alpha: Int
            get() = color.alpha
        override val packedARGB: Int
            get() = color.rgb
        override val packedRGB: Int
            get() = color.rgb and 0xFFFFFF

        override fun putRGBA(buffer: ByteBuffer, index: Int) {
            buffer.put(index, color.red.toByte())
            buffer.put(index + 1, color.green.toByte())
            buffer.put(index + 2, color.blue.toByte())
            buffer.put(index + 3, color.alpha.toByte())
        }
    }

    class PackedRGBA(
        override var packedRGBA: Int
    ) : Color() {
        override val red: Int
            get() = packedRGBA ushr 24
        override val green: Int
            get() = (packedRGBA ushr 16) and 0xFF
        override val blue: Int
            get() = (packedRGBA ushr 8) and 0xFF
        override val alpha: Int
            get() = packedRGBA and 0xFF

        override val packedARGB: Int
            get() = (packedRGBA shl 8) or (packedRGBA ushr 24)
        override val packedBGRA: Int
            get() = ((packedRGBA and 0x0000FF00) shl 16) or (packedRGBA and 0x00FF0000) or ((packedRGBA ushr 16) and 0xFF00) or (packedRGBA and 0xFF.toInt())
        override val packedABGR: Int
            get() = Integer.reverseBytes(packedRGBA)
        override val packedRGB: Int
            get() = packedRGBA ushr 8
        override val packedBGR: Int
            get() = ((packedRGBA and 0x0000FF00) shl 8) or ((packedRGBA and 0x00FF0000) ushr 8) or ((packedRGBA ushr 24) and 0xFF)
    }

    class PackedARGB(
        override var packedARGB: Int
    ) : Color() {
        override val red: Int
            get() = (packedARGB ushr 16) and 0xFF
        override val green: Int
            get() = (packedARGB ushr 8) and 0xFF
        override val blue: Int
            get() = packedARGB and 0xFF
        override val alpha: Int
            get() = packedARGB ushr 24

        override val packedRGBA: Int
            get() = (packedARGB shl 8) or (packedARGB ushr 24)
        override val packedBGRA: Int
            get() = Integer.reverseBytes(packedARGB)
        override val packedABGR: Int
            get() = (packedARGB and 0xFF000000.toInt()) or (packedARGB and 0xFF) shl 16 or (packedARGB and 0xFF00) or ((packedARGB ushr 16) and 0xFF)
        override val packedRGB: Int
            get() = packedARGB and 0xFFFFFF
        override val packedBGR: Int
            get() = ((packedARGB and 0xFF) shl 16) or (packedARGB and 0xFF00) or ((packedARGB ushr 16) and 0xFF)
    }

    class PackedBGRA(
        override var packedBGRA: Int
    ) : Color() {
        override val red: Int
            get() = (packedBGRA ushr 8) and 0xFF
        override val green: Int
            get() = (packedBGRA ushr 16) and 0xFF
        override val blue: Int
            get() = packedBGRA ushr 24
        override val alpha: Int
            get() = packedBGRA and 0xFF

        override val packedRGBA: Int
            get() = ((packedBGRA and 0x0000FF00) shl 16) or (packedBGRA and 0x00FF0000) or ((packedBGRA ushr 16) and 0xFF00) or (packedBGRA and 0xFF)
        override val packedARGB: Int
            get() = (packedBGRA shl 24) or ((packedBGRA and 0x0000FF00) shl 8) or ((packedBGRA ushr 8) and 0x0000FF00) or (packedBGRA ushr 24)
        override val packedABGR: Int
            get() = (packedBGRA shl 24) or ((packedBGRA ushr 8) and 0x00FFFF00) or ((packedBGRA ushr 8) and 0xFF)
        override val packedRGB: Int
            get() = ((packedBGRA and 0x0000FF00) shl 8) or ((packedBGRA ushr 8) and 0x0000FF00) or (packedBGRA ushr 24)
        override val packedBGR: Int
            get() = (packedBGRA ushr 8) and 0xFFFFFF
    }

    class PackedABGR(
        override var packedABGR: Int
    ) : Color() {
        override val red: Int
            get() = packedABGR and 0xFF
        override val green: Int
            get() = (packedABGR ushr 8) and 0xFF
        override val blue: Int
            get() = (packedABGR ushr 16) and 0xFF
        override val alpha: Int
            get() = packedABGR ushr 24

        override val packedRGBA: Int
            get() = ((packedABGR and 0xFF) shl 24) or ((packedABGR and 0xFF00) shl 8) or ((packedABGR ushr 8) and 0xFF00) or (packedABGR ushr 24)
        override val packedARGB: Int
            get() = (packedABGR and 0xFF000000.toInt()) or ((packedABGR and 0xFF) shl 16) or (packedABGR and 0xFF00) or ((packedABGR ushr 16) and 0xFF)
        override val packedBGRA: Int
            get() = ((packedABGR and 0x00FF0000) shl 8) or ((packedABGR and 0x0000FF00) shl 8) or ((packedABGR and 0xFF) shl 8) or (packedABGR ushr 24)
        override val packedRGB: Int
            get() = ((packedABGR and 0xFF) shl 16) or (packedABGR and 0xFF00) or ((packedABGR ushr 16) and 0xFF)
        override val packedBGR: Int
            get() = packedABGR and 0xFFFFFF
    }

    class PackedRGB(
        override var packedRGB: Int
    ) : Color() {
        override val red: Int
            get() = (packedRGB ushr 16) and 0xFF
        override val green: Int
            get() = (packedRGB ushr 8) and 0xFF
        override val blue: Int
            get() = packedRGB and 0xFF
        override val alpha: Int
            get() = 255
        override val alphaF: Float
            get() = 1f

        override val packedRGBA: Int
            get() = (packedRGB shl 8) or 0xFF
        override val packedARGB: Int
            get() = packedRGB or 0xFF000000.toInt()
        override val packedBGRA: Int
            get() = ((packedRGB and 0xFF) shl 24) or (packedRGB and 0x00FF00) or ((packedRGB ushr 8) and 0xFF00) or 0xFF
        override val packedABGR: Int
            get() = ((packedRGB and 0xFF) shl 16) or (packedRGB and 0xFF00) or ((packedRGB ushr 16) and 0xFF) or 0xFF000000.toInt()
        override val packedBGR: Int
            get() = ((packedRGB and 0xFF) shl 16) or (packedRGB and 0xFF00) or ((packedRGB ushr 16) and 0xFF)
    }

    class PackedBGR(
        override var packedBGR: Int
    ) : Color() {
        override val red: Int
            get() = packedBGR and 0xFF
        override val green: Int
            get() = (packedBGR ushr 8) and 0xFF
        override val blue: Int
            get() = (packedBGR ushr 16) and 0xFF
        override val alpha: Int
            get() = 255
        override val alphaF: Float
            get() = 1f

        override val packedRGBA: Int
            get() = ((packedBGR and 0xFF) shl 24) or ((packedBGR and 0xFF00) shl 8) or ((packedBGR ushr 8) and 0xFF00) or 0xFF
        override val packedARGB: Int
            get() = ((packedBGR and 0xFF) shl 16) or (packedBGR and 0xFF00) or ((packedBGR ushr 16) and 0xFF) or 0xFF000000.toInt()
        override val packedBGRA: Int
            get() = (packedBGR shl 8) or 0xFF
        override val packedABGR: Int
            get() = packedBGR or 0xFF000000.toInt()
        override val packedRGB: Int
            get() = ((packedBGR and 0xFF) shl 16) or (packedBGR and 0xFF00) or ((packedBGR ushr 16) and 0xFF)
    }

    class IntRGBA(
        override var red: Int,
        override var green: Int,
        override var blue: Int,
        override var alpha: Int
    ) : Color() {
        override fun putRGBA(buffer: ByteBuffer, index: Int) {
            buffer.put(index, red.toByte())
            buffer.put(index + 1, green.toByte())
            buffer.put(index + 2, blue.toByte())
            buffer.put(index + 3, alpha.toByte())
        }
    }

    class IntRGB(
        override var red: Int,
        override var green: Int,
        override var blue: Int
    ) : Color() {
        override val alpha: Int
            get() = 255
        override val alphaF: Float
            get() = 1f

        override fun putRGBA(buffer: ByteBuffer, index: Int) {
            buffer.put(index, red.toByte())
            buffer.put(index + 1, green.toByte())
            buffer.put(index + 2, blue.toByte())
            buffer.put(index + 3, 255.toByte())
        }
    }

    class FloatRGBA(
        override var redF: Float,
        override var greenF: Float,
        override var blueF: Float,
        override var alphaF: Float
    ) : Color() {
        override fun putRGBA(buffer: ByteBuffer, index: Int) {
            buffer.put(index, red.toByte())
            buffer.put(index + 1, green.toByte())
            buffer.put(index + 2, blue.toByte())
            buffer.put(index + 3, alpha.toByte())
        }
    }

    class FloatRGB(
        override var redF: Float,
        override var greenF: Float,
        override var blueF: Float
    ) : Color() {
        override val alpha: Int
            get() = 255
        override val alphaF: Float
            get() = 1f

        override fun putRGBA(buffer: ByteBuffer, index: Int) {
            buffer.put(index, red.toByte())
            buffer.put(index + 1, green.toByte())
            buffer.put(index + 2, blue.toByte())
            buffer.put(index + 3, 255.toByte())
        }
    }

    class VecIntRGBA(
        override var vecRGBA: Vector4ic
    ) : Color() {
        override val red: Int
            get() = vecRGBA.x()
        override val green: Int
            get() = vecRGBA.y()
        override val blue: Int
            get() = vecRGBA.z()
        override val alpha: Int
            get() = vecRGBA.w()

        override fun putRGBA(buffer: ByteBuffer, index: Int) {
            buffer.put(index, red.toByte())
            buffer.put(index + 1, green.toByte())
            buffer.put(index + 2, blue.toByte())
            buffer.put(index + 3, alpha.toByte())
        }
    }

    class VecIntRGB(
        override var vecRGB: Vector3ic
    ) : Color() {
        override val red: Int
            get() = vecRGB.x()
        override val green: Int
            get() = vecRGB.y()
        override val blue: Int
            get() = vecRGB.z()
        override val alpha: Int
            get() = 255
        override val alphaF: Float
            get() = 1f

        override fun putRGBA(buffer: ByteBuffer, index: Int) {
            buffer.put(index, red.toByte())
            buffer.put(index + 1, green.toByte())
            buffer.put(index + 2, blue.toByte())
            buffer.put(index + 3, 255.toByte())
        }
    }

    class VecFloatRGBA(
        override var vecRGBAF: Vector4fc
    ) : Color() {
        override val redF: Float
            get() = vecRGBAF.x()
        override val greenF: Float
            get() = vecRGBAF.y()
        override val blueF: Float
            get() = vecRGBAF.z()
        override val alphaF: Float
            get() = vecRGBAF.w()

        override fun putRGBA(buffer: ByteBuffer, index: Int) {
            buffer.put(index, red.toByte())
            buffer.put(index + 1, green.toByte())
            buffer.put(index + 2, blue.toByte())
            buffer.put(index + 3, alpha.toByte())
        }
    }

    class VecFloatRGB(
        override var vecRGBF: Vector3fc
    ) : Color() {
        override val redF: Float
            get() = vecRGBF.x()
        override val greenF: Float
            get() = vecRGBF.y()
        override val blueF: Float
            get() = vecRGBF.z()
        override val alpha: Int
            get() = 255
        override val alphaF: Float
            get() = 1f

        override fun putRGBA(buffer: ByteBuffer, index: Int) {
            buffer.put(index, red.toByte())
            buffer.put(index + 1, green.toByte())
            buffer.put(index + 2, blue.toByte())
            buffer.put(index + 3, 255.toByte())
        }
    }

    class Cached(
        color: Color
    ) : Color() {
        override val red = color.red
        override val green = color.green
        override val blue = color.blue
        override val alpha = color.alpha
        override val redF = color.redF
        override val greenF = color.greenF
        override val blueF = color.blueF
        override val alphaF = color.alphaF
        override val packedRGBA = color.packedRGBA
        override val packedARGB = color.packedARGB
        override val packedBGRA = color.packedBGRA
        override val packedABGR = color.packedABGR
        override val packedRGB = color.packedRGB
        override val packedBGR = color.packedBGR
        override val vecRGBA = color.vecRGBA
        override val vecARGB = color.vecARGB
        override val vecBGRA = color.vecBGRA
        override val vecABGR = color.vecABGR
        override val vecRGB = color.vecRGB
        override val vecBGR = color.vecBGR
        override val vecRGBAF = color.vecRGBAF
        override val vecARGBF = color.vecARGBF
        override val vecBGRAF = color.vecBGRAF
        override val vecABGRF = color.vecABGRF
        override val vecRGBF = color.vecRGBF
        override val vecBGRF = color.vecBGRF
    }
}