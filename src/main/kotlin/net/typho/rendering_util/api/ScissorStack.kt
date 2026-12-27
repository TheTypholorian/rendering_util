package net.typho.rendering_util.api

import net.typho.rendering_util.util.GuiRect

interface ScissorStack {
    fun push(rect: GuiRect)

    fun pop()

    fun isEmpty(): Boolean

    fun current(): GuiRect
}