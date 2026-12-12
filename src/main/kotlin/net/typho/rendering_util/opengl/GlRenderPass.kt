package net.typho.rendering_util.opengl

import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuPrimitiveType
import net.typho.rendering_util.api.GpuTexture
import net.typho.rendering_util.api.GpuVertexArray
import net.typho.rendering_util.api.RenderPass
import net.typho.rendering_util.api.RenderPipeline
import org.lwjgl.opengl.GL11.glDrawElements

open class GlRenderPass(
    @JvmField
    val context: GlRenderContext,
    override val pipeline: RenderPipeline
) : RenderPass {
    override lateinit var vertexArray: GpuVertexArray

    override fun setUniform(name: String, value: Any) {
        val shader = pipeline.setup.shader as GlShader
        context.stateManager.shader = shader
        val uniform = shader.getUniform(name) ?: return

        if (value is GpuTexture) {
            val id = shader.getTextureBindingId(name)
            uniform.set(id)
            context.stateManager.activeTextureSlot = id
            context.stateManager.texture2D = value as GlTexture2D // TODO
        } else {
            uniform.set(value)
        }
    }

    override fun drawIndexed(
        type: GpuPrimitiveType,
        count: Int,
        indexType: GpuDataType
    ) {
        context.stateManager.shader = pipeline.setup.shader
        context.stateManager.vertexArray = vertexArray
        glDrawElements(type.glId, count, indexType.glId, 0L)
    }

    override fun close() {
    }
}