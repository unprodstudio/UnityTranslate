package xyz.bluspring.unitytranslate.standalone.input

import com.mojang.blaze3d.platform.MacosUtil
import com.mojang.blaze3d.platform.Window
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonInfo
import net.minecraft.client.input.PreeditEvent
import org.lwjgl.sdl.SDLEvents
import org.lwjgl.sdl.SDLKeyboard
import org.lwjgl.sdl.SDL_Event
import org.lwjgl.sdl.SDL_KeyboardEvent
import xyz.bluspring.unitytranslate.standalone.UnityTranslateStandalone

class SDLEventHandlerUT(val window: Window) {
    private val dropFiles = mutableListOf<String>()

    private val SDL_Event.windowHandle: Long
        get() = SDLEvents.SDL_GetWindowFromEvent(this)

    fun pollEvents() {
        SDL_Event.malloc().use { event ->
            while (SDLEvents.SDL_PollEvent(event)) {
                when (event.type()) {
                    SDLEvents.SDL_EVENT_KEY_DOWN, SDLEvents.SDL_EVENT_KEY_UP -> this.handleKeyEvent(event)
                    SDLEvents.SDL_EVENT_TEXT_EDITING -> this.handleTextEditingEvent(event)
                    SDLEvents.SDL_EVENT_TEXT_INPUT -> this.handleTextInputEvent(event)
                    SDLEvents.SDL_EVENT_KEYMAP_CHANGED -> this.handleKeymapChangedEvent()
                    SDLEvents.SDL_EVENT_MOUSE_MOTION -> this.handleMouseMotionEvent(event)
                    SDLEvents.SDL_EVENT_MOUSE_BUTTON_DOWN, SDLEvents.SDL_EVENT_MOUSE_BUTTON_UP -> this.handleMouseButtonEvent(event)
                    SDLEvents.SDL_EVENT_MOUSE_WHEEL -> this.handleMouseWheelEvent(event)
                    SDLEvents.SDL_EVENT_DROP_FILE -> this.handleDropFileEvent(event)
                    SDLEvents.SDL_EVENT_DROP_BEGIN -> this.handleDropBeginEvent()
                    SDLEvents.SDL_EVENT_DROP_COMPLETE -> this.handleDropCompleteEvent()
                    else -> this.window.handleEvent(event)
                }
            }
        }
    }

    fun pumpEvents() {
        this.flushInputEvents()
        this.pollEvents()
    }

    fun flushInputEvents() {
        SDLEvents.SDL_PumpEvents()
        SDLEvents.SDL_FlushEvents(SDLEvents.SDL_EVENT_KEY_DOWN, SDLEvents.SDL_EVENT_PEN_AXIS)
    }

    private fun handleKeymapChangedEvent() {
    }

    private fun handleKeyEvent(event: SDL_Event) {
        val keyEvent = event.key()
        val action = getKeyAction(keyEvent)
        if (action != null) {
            val key = KeyEvent(keyEvent.scancode(), keyEvent.key(), keyEvent.mod().toInt(), keyEvent.repeat())
            UnityTranslateStandalone.execute {
                Keyboard.keyPress(event.windowHandle, action, key)
            }
        }
    }

    private fun getKeyAction(event: SDL_KeyboardEvent): Int? {
        val released = event.type() == 769
        if (MacosUtil.IS_MACOS && event.scancode() == 57) {
            return if (released) null else if ((event.mod().toInt() and 8192) != 0) 1 else 0
        } else {
            return if (released) 0 else (if (event.repeat()) -1 else 1)
        }
    }

    private fun handleTextInputEvent(event: SDL_Event) {
        val text = event.text().textString()
        if (text != null) {
            val handle = event.windowHandle
//            UnityTranslateStandalone.execute { Keyboard.textInput(handle, text) }
        }
    }

    private fun handleTextEditingEvent(event: SDL_Event) {
        val edit = event.edit()
        val preedit = PreeditEvent.fromSdlTextEditing(edit.textString(), edit.start(), edit.length())
        val handle = event.windowHandle
//        UnityTranslateStandalone.execute { Keyboard.textEditing(handle, preedit) }
    }

    private fun handleMouseMotionEvent(event: SDL_Event) {
        val motion = event.motion()
        val handle = event.windowHandle
        UnityTranslateStandalone.execute {
            Mouse.onMove(
                handle,
                motion.x().toDouble(),
                motion.y().toDouble(),
//                motion.xrel().toDouble(),
//                motion.yrel().toDouble()
            )
        }
    }

    private fun handleMouseButtonEvent(event: SDL_Event) {
        val buttonEvent = event.button()
        val action = if (event.type() == 1025) 1 else 0
        val buttonInfo = MouseButtonInfo(buttonEvent.button().toInt(), SDLKeyboard.SDL_GetModState().toInt())
        val handle = event.windowHandle
//        UnityTranslateStandalone.execute { Mouse.onButton(handle, buttonInfo, action) }
    }

    private fun handleDropFileEvent(event: SDL_Event) {
        val data = event.drop().dataString()
        if (data != null) {
            this.dropFiles.add(data)
        }
    }

    private fun handleDropBeginEvent() {
        this.dropFiles.clear()
    }

    private fun handleMouseWheelEvent(event: SDL_Event) {
        val wheel = event.wheel()
        val handle = event.windowHandle
        UnityTranslateStandalone.execute {
            Mouse.onScroll(handle, wheel.x().toDouble(), wheel.y().toDouble())
        }
    }

    private fun handleDropCompleteEvent() {
        if (this.dropFiles.isNotEmpty()) {
            val files = this.dropFiles.toList()
//            UnityTranslateStandalone.execute { Mouse.onDrop(files) }
        }

        this.dropFiles.clear()
    }
}
