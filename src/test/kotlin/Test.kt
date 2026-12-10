import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.opengl.GlContextBuilder
import org.lwjgl.glfw.GLFW.glfwTerminate
import java.awt.Dimension

fun main() {
    val window = GlfwWindow.Builder(Dimension(1080, 800), "Test Window")
        .buildOpenGL(GlContextBuilder().version(3, 3).debug(true))

    val buffer = window.context.createBuffer((2 * Float.SIZE_BYTES + 4) * 3, GlBufferTarget.ARRAY_BUFFER, GlBufferUsage.STATIC_DRAW)
    window.context.upload(buffer, GlBufferTarget.ARRAY_BUFFER) {
        putFloat(-0.5f).putFloat(-0.5f).put(0xFF.toByte()).put(0.toByte()).put(0.toByte()).put(0xFF.toByte())
        putFloat(0f).putFloat(0.75f).put(0.toByte()).put(0xFF.toByte()).put(0.toByte()).put(0xFF.toByte())
        putFloat(0.5f).putFloat(-0.5f).put(0.toByte()).put(0.toByte()).put(0xFF.toByte()).put(0xFF.toByte())
    }

    while (!window.shouldClose) {
        window.pollEvents()
        window.swapBuffers()
    }

    buffer.close()
    window.close()
    glfwTerminate()
}