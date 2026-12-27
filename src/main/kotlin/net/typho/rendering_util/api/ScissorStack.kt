package net.typho.rendering_util.api

import net.typho.rendering_util.util.GuiRect

interface ScissorStack {
    val size: Int

    fun push(rect: GuiRect)

    fun pop()

    fun current(): GuiRect
}