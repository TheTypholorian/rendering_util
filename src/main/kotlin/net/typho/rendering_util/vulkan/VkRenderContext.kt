package net.typho.rendering_util.vulkan

import net.typho.rendering_util.api.RenderContext
import org.lwjgl.vulkan.KHRSurface.vkDestroySurfaceKHR
import org.lwjgl.vulkan.VK10.vkDestroyInstance
import org.lwjgl.vulkan.VkInstance

abstract class VkRenderContext(
    // TODO should the VkInstance be global?
    @JvmField
    val instance: VkInstance,
    @JvmField
    val surface: Long
) : RenderContext {
    override fun close() {
        super.close()
        vkDestroySurfaceKHR(instance, surface, null)
        vkDestroyInstance(instance, null)
    }
}