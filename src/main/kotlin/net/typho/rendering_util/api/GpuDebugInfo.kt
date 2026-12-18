package net.typho.rendering_util.api

class GpuDebugInfo(
    @JvmField
    val applyDebugNames: Boolean
) {
    @JvmField
    var buffers = 0
    @JvmField
    var shaders = 0
    @JvmField
    var texture2Ds = 0
    @JvmField
    var vertexArrays = 0

    fun isEmpty() = buffers == 0 && shaders == 0 && texture2Ds == 0 && vertexArrays == 0

    fun ensureEmpty(message: String) {
        if (!isEmpty()) {
            System.err.println("$message: $buffers buffer(s), $shaders shader(s), $texture2Ds 2D texture(s), $vertexArrays vertex array(s)")
        }
    }
}
