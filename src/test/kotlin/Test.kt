import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuShaderType
import net.typho.rendering_util.api.GpuVertexElement
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.opengl.GlContextBuilder
import org.lwjgl.glfw.GLFW.glfwTerminate
import org.lwjgl.opengl.GL11.GL_TRIANGLES
import org.lwjgl.opengl.GL11.glDrawArrays
import org.lwjgl.opengl.GL11.glViewport
import java.awt.Dimension

fun main() {
    val window = GlfwWindow.Builder(Dimension(1080, 800), "Test Window")
        .buildOpenGL(GlContextBuilder().version(3, 3).debug(true))
    val context = window.context

    window.setFramebufferSizeCallback { window, width, height ->
        glViewport(0, 0, width, height)
    }

    val format = GpuVertexFormat(
        GpuVertexElement("a_Position", GpuDataType.FLOAT, 2),
        GpuVertexElement("a_Color", GpuDataType.UNSIGNED_BYTE, 4, interpretation = GpuVertexElement.Interpretation.NORMALIZED),
    )
    val vertexBuffer = context.createBuffer(
        format * 3,
        GlBufferTarget.ARRAY_BUFFER,
        GlBufferUsage.STATIC_DRAW
    )
    context.upload(vertexBuffer, GlBufferTarget.ARRAY_BUFFER) {
        putFloat(0.5f).putFloat(-0.5f)
        put(0)
        put(0)
        put(0xFF.toByte())
        put(0xFF.toByte())

        putFloat(0f).putFloat(0.75f)
        put(0)
        put(0xFF.toByte())
        put(0)
        put(0xFF.toByte())

        putFloat(-0.5f).putFloat(-0.5f)
        put(0xFF.toByte())
        put(0)
        put(0)
        put(0xFF.toByte())
    }
    val vertexArray = context.createVertexArray(vertexBuffer, format, null)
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

    while (!window.shouldClose) {
        context.stateManager.shader = shader
        context.stateManager.vertexArray = vertexArray

        glDrawArrays(GL_TRIANGLES, 0, 3)

        window.pollEvents()
        window.swapBuffers()
    }

    vertexArray.close()
    window.close()
    glfwTerminate()
}