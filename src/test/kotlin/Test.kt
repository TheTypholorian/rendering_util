import net.typho.rendering_util.glfw.GlfwWindow
import org.lwjgl.glfw.GLFW.glfwTerminate
import java.awt.Dimension

fun main() {
    val window = GlfwWindow.Builder(Dimension(1080, 800), "Test Window")
        .contextVersion(3, 3)
        .build()

    while (!window.shouldClose) {
        window.pollEvents()
        window.swapBuffers()
    }

    window.close()
    glfwTerminate()
}