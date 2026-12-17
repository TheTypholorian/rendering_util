package net.typho.rendering_util.api

interface GpuShader<I : ShaderInterface> : AutoCloseable {
    val format: GpuVertexFormat
    val `interface`: I

    fun updateUniforms()

    fun <U : GpuUniformBuffer> attachUniform(name: String, buffer: U): U

    fun attachTexture(name: String): TextureBindingPoint

    fun interface TextureBindingPoint {
        fun set(texture: GpuTexture2D) // TODO
    }
}