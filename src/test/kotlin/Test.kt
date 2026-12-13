import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuPrimitiveType
import net.typho.rendering_util.api.GpuShaderType
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.api.RenderSetup
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlContextBuilder
import net.typho.rendering_util.util.FontAtlas
import org.lwjgl.glfw.GLFW.glfwGetTime
import org.lwjgl.glfw.GLFW.glfwSwapInterval
import org.lwjgl.glfw.GLFW.glfwTerminate
import org.lwjgl.opengl.GL11.GL_BLEND
import org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA
import org.lwjgl.opengl.GL11.GL_SRC_ALPHA
import org.lwjgl.opengl.GL11.glBlendFunc
import org.lwjgl.opengl.GL11.glEnable
import java.awt.Color
import java.awt.Dimension
import kotlin.io.path.Path

fun main() {
    val window = GlfwWindow.Builder(Dimension(1080, 800), "Test Window")
        .buildOpenGL(GlContextBuilder().debug(true))
        //.buildVulkan(VkContextBuilder().validationLayer("VK_LAYER_KHRONOS_validation").extension("VK_EXT_debug_utils"))
    val context = window.context

    window.setFramebufferSizeCallback { window, width, height ->
        context.viewport(0, 0, width, height)
    }

    /*
    val vertexBuffer = context.createBuffer(
        textFormat * 4,
        GlBufferTarget.ARRAY_BUFFER,
        GlBufferUsage.STATIC_DRAW
    )
    context.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, vertexBuffer.slice()) {
        fun vertex(x: Float, y: Float, u: Float, v: Float, r: Int, g: Int, b: Int, a: Int) {
            putFloat(x).putFloat(y).putFloat(u).putFloat(v).put(r.toByte()).put(g.toByte()).put(b.toByte()).put(a.toByte())
        }

        vertex(-1f, -1f, 0f, 0f, 0xFF, 0, 0, 0xFF)
        vertex(-1f, 1f, 0f, 1f, 0xFF, 0xFF, 0, 0xFF)
        vertex(1f, 1f, 1f, 1f, 0, 0xFF, 0, 0xFF)
        vertex(1f, -1f, 1f, 0f, 0, 0, 0xFF, 0xFF)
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
    val vertexArray = context.createVertexArray(textFormat, vertexBuffer, indexBuffer)
    */
    val textShader = context.createShader(
        GpuVertexFormat.text,
        listOf("f_Color"),
        mapOf(
            GpuShaderType.VERTEX to """
                #version 330 core
                
                in vec2 a_Position;
                in vec2 a_TexCoord;
                in vec4 a_Color;

                out vec2 v_TexCoord;
                out vec4 v_Color;
                
                uniform ivec2 u_ScreenSize;

                void main() {
                    gl_Position = vec4(a_Position / vec2(u_ScreenSize) * 2 + vec2(-1, 1), 0.0, 1.0);
                    v_TexCoord = a_TexCoord;
                    v_Color = a_Color;
                }
            """.trimIndent(),
            GpuShaderType.FRAGMENT to """
                #version 330 core
                
                uniform sampler2D u_Texture;

                in vec2 v_TexCoord;
                in vec4 v_Color;
                
                out vec4 f_Color;

                void main() {
                    f_Color = vec4(v_Color.rgb, v_Color.a * texture(u_Texture, v_TexCoord).r);
                }
            """.trimIndent()
        )
    )

    glEnable(GL_BLEND)
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA)

    val textPipeline = context.createPipeline(RenderSetup(textShader))
    val fontAtlas = FontAtlas(context, Path("JetBrainsMono-Regular.ttf"), 512, 0 until 128, 22f)
    val text = "Hello World!\nTrying multiple lines\n\tWhat about tabs?\nX\tTesting tab alignment\nMin char is ! and max char is ~"
    val textDraw = fontAtlas.createTextBuffer(text, 0, 0, 0, 255)

    glfwSwapInterval(0)

    while (!window.shouldClose) {
        context.clearColor(Color.getHSBColor(glfwGetTime().toFloat() / 4f, 1f, 1f))

        context.createPass(textPipeline).use { pass ->
            pass.setUniform("u_ScreenSize", window.framebufferSize)
            pass.draw(textDraw)
        }

        window.pollEvents()
        context.swapBuffers()
    }

    // TODO
    textDraw.vertexArray.vertexBuffer.close()
    textDraw.vertexArray.close()
    fontAtlas.close()
    textShader.close()

    window.close()
    glfwTerminate()
}