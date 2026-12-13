package net.typho.rendering_util.api

data class GpuVertexElement @JvmOverloads constructor(
    @JvmField
    val name: String,
    @JvmField
    val type: GpuDataType,
    @JvmField
    val count: Int,
    /**
     * Padding (in bytes) after this element before the next.
     */
    @JvmField
    val padding: Int = 0,
    @JvmField
    val interpretation: Interpretation = if (type.integer) Interpretation.INTEGER else Interpretation.REGULAR
) {
    companion object {
        @JvmField
        val position = GpuVertexElement("a_Position", GpuDataType.FLOAT, 3)
        @JvmField
        val texCoord = GpuVertexElement("a_TexCoord", GpuDataType.FLOAT, 2)
        @JvmField
        val color = GpuVertexElement("a_Color", GpuDataType.UNSIGNED_BYTE, 4, interpretation = Interpretation.NORMALIZED)
    }

    enum class Interpretation {
        /**
         * Converts everything to a float. Reading as an integer value in the shader is not allowed.
         *
         * Equivalent to [glVertexAttribPointer][org.lwjgl.opengl.GL20.glVertexAttribPointer] with normalize = false
         */
        REGULAR,
        /**
         * Just like [REGULAR], except values are divided by the maximum value that data type can store.
         *
         * Equivalent to [glVertexAttribPointer][org.lwjgl.opengl.GL20.glVertexAttribPointer] with normalize = true
         */
        NORMALIZED,
        /**
         * For int types when you want to read it as an integer in the shader.
         *
         * Equivalent to [glVertexAttribIPointer][org.lwjgl.opengl.GL30.glVertexAttribIPointer]
         */
        INTEGER
    }
}