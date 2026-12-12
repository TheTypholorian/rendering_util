import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuPrimitiveType
import net.typho.rendering_util.api.GpuShaderType
import net.typho.rendering_util.api.GpuTextureFormat
import net.typho.rendering_util.api.GpuVertexElement
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.opengl.GlContextBuilder
import org.lwjgl.glfw.GLFW.glfwGetTime
import org.lwjgl.glfw.GLFW.glfwTerminate
import org.lwjgl.opengl.GL11.GL_BLEND
import org.lwjgl.opengl.GL11.GL_DST_COLOR
import org.lwjgl.opengl.GL11.GL_SRC_COLOR
import org.lwjgl.opengl.GL11.glBlendFunc
import org.lwjgl.opengl.GL11.glEnable
import org.lwjgl.opengl.GL13.GL_SUBTRACT
import org.lwjgl.opengl.GL14.glBlendEquation
import java.awt.Color
import java.awt.Dimension
import java.nio.ByteBuffer

fun main() {
    val window = GlfwWindow.Builder(Dimension(1080, 800), "Test Window")
        .buildOpenGL(GlContextBuilder().debug(true))
        //.buildVulkan(VkContextBuilder().validationLayer("VK_LAYER_KHRONOS_validation").extension("VK_EXT_debug_utils"))
    val context = window.context as RenderContext

    window.setFramebufferSizeCallback { window, width, height ->
        context.viewport(0, 0, width, height)
    }

    val format = GpuVertexFormat(
        GpuVertexElement("a_Position", GpuDataType.FLOAT, 2),
        GpuVertexElement("a_Color", GpuDataType.UNSIGNED_BYTE, 4, interpretation = GpuVertexElement.Interpretation.NORMALIZED),
    )
    val vertexBuffer = context.createBuffer(
        format * 4,
        GlBufferTarget.ARRAY_BUFFER,
        GlBufferUsage.STATIC_DRAW
    )
    context.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, vertexBuffer.slice()) {
        fun vertex(x: Float, y: Float, r: Int, g: Int, b: Int, a: Int) {
            putFloat(x).putFloat(y).put(r.toByte()).put(g.toByte()).put(b.toByte()).put(a.toByte())
        }

        vertex(-1f, -1f, 0xFF, 0, 0, 0xFF)
        vertex(-1f, 1f, 0xFF, 0xFF, 0, 0xFF)
        vertex(1f, 1f, 0, 0xFF, 0, 0xFF)
        vertex(1f, -1f, 0, 0, 0xFF, 0xFF)
    }
    val indexBuffer = context.createBuffer(
        Int.SIZE_BYTES * 6,
        GlBufferTarget.ELEMENT_ARRAY_BUFFER,
        GlBufferUsage.STATIC_DRAW
    )
    context.uploadToBuffer(GlBufferTarget.ELEMENT_ARRAY_BUFFER, indexBuffer.slice()) {
        putInt(0)
        putInt(1)
        putInt(2)
        putInt(2)
        putInt(3)
        putInt(0)
    }
    val vertexArray = context.createVertexArray(format, vertexBuffer, indexBuffer)
    val shader = context.createShader(
        format,
        listOf("f_Color"),
        mapOf(
            GpuShaderType.VERTEX to """
                #version 330 core
                
                in vec2 a_Position;
                in vec4 a_Color;

                out vec4 v_Color;

                void main() {
                    gl_Position = vec4(a_Position, 0.0, 1.0);
                    v_Color = a_Color;
                }
            """.trimIndent(),
            GpuShaderType.FRAGMENT to """
                #version 330 core

                in vec4 v_Color;
                
                out vec4 f_Color;

                void main() {
                    f_Color = v_Color;
                }
            """.trimIndent()
        )
    )

    glEnable(GL_BLEND)
    glBlendEquation(GL_SUBTRACT)
    glBlendFunc(GL_SRC_COLOR, GL_DST_COLOR)

    val texture = context.createTexture2D(4, 4, GpuTextureFormat.RGBA8_UINT)
    context.uploadToTexture(texture, GpuTextureFormat.RGBA8_UINT, ByteBuffer.)

    while (!window.shouldClose) {
        context.clearColor(Color.getHSBColor(glfwGetTime().toFloat() / 4f, 1f, 1f))

        context.drawIndexed(shader, vertexArray, GpuPrimitiveType.TRIANGLES, 6, GpuDataType.UNSIGNED_INT)

        window.pollEvents()
        context.swapBuffers()
    }

    window.close()
    glfwTerminate()
}