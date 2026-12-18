package net.typho.rendering_util.api

import java.nio.ByteBuffer

interface GpuBuffer : GpuObject {
    val length: Int

    fun slice() = Slice(this, 0, length)

    fun slice(offset: Int) = Slice(this, offset, length - offset)

    fun slice(offset: Int, length: Int) = Slice(this, offset, length)

    data class Slice(
        @JvmField
        val buffer: GpuBuffer,
        @JvmField
        val offset: Int,
        @JvmField
        val length: Int
    ) {
        fun slice(offset: Int) = copy(offset = this.offset + offset, length = this.length - offset)

        fun slice(offset: Int, length: Int) = copy(offset = this.offset + offset, length = length)
    }

    interface Mapped : AutoCloseable {
        val slice: Slice
        val data: ByteBuffer
    }
}