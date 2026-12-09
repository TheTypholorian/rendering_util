package net.typho.rendering_util.glfw

import org.lwjgl.glfw.GLFW.GLFW_FALSE
import org.lwjgl.glfw.GLFW.GLFW_TRUE

fun Boolean.toGlfwInt() = if (this) GLFW_TRUE else GLFW_FALSE

fun Int.fromGlfwBoolean() = this == GLFW_TRUE