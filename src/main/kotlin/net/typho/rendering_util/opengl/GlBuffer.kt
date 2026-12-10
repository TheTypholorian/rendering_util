package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuBuffer
import org.lwjgl.opengl.GL15.glBufferData
import org.lwjgl.opengl.GL15.glGenBuffers

open class GlBuffer(
    id: Int,
    override val length: Int,
    isExternal: Boolean
) : GlObject(id, isExternal), GpuBuffer {
    constructor(length: Int) : this(glGenBuffers().also {
        glBufferData()
    }, length, false)

    override fun close0() {
    }
}