package net.typho.rendering_util.api

import net.typho.standard_util.gui.GuiRect

interface ScissorStack {
    val size: Int

    fun push(rect: GuiRect)

    fun pop()

    fun last(): GuiRect?

    fun current(): GuiRect
}