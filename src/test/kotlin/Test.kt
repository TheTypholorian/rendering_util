import net.typho.rendering_util.glfw.GlfwWindow
import org.lwjgl.glfw.GLFW.glfwTerminate

fun main() {
    val window = GlfwWindow.Builder(1080, 800, "Test Window")
        .build()

    while (!window.shouldClose) {
        window.pollEvents()
        window.swapBuffers()
    }

    glfwTerminate()
}