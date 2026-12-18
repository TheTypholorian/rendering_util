package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.*
import org.lwjgl.opengl.GL11.glDrawElements

open class GlRenderPass<I : ShaderInterface>(
    @JvmField
    val context: GlRenderContext,
    @JvmField
    val pipeline: RenderPipeline<I>
) : RenderPass<I> {
    override lateinit var vertexArray: GpuVertexArray
    override val `interface`: I
        get() = pipeline.setup.shader.`interface`

    override fun drawIndexed(
        type: GpuPrimitiveType,
        count: Int,
        indexType: GpuDataType
    ) {
        context.stateManager.shader = pipeline.setup.shader
        pipeline.setup.shader.updateUniforms()
        context.stateManager.vertexArray = vertexArray
        glDrawElements(type.glId, count, indexType.glId, 0L)
    }

    override fun close() {
    }
}