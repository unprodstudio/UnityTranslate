package xyz.bluspring.unitytranslate.standalone.platform.windows

import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

// I think this is my first time using Panama.... interesting.
object User32 {
    private val linker = Linker.nativeLinker()
    private val arena = Arena.ofShared()

    private val library = SymbolLookup.libraryLookup("user32.dll", arena)

    // https://learn.microsoft.com/en-us/windows/win32/api/winuser/nf-winuser-getwindowlongptrw
    private val GetWindowLongPtrW = library.findOrThrow("GetWindowLongPtrW").let { addr ->
        val descriptor = FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
        linker.downcallHandle(addr, descriptor)
    }

    // https://learn.microsoft.com/en-us/windows/win32/api/winuser/nf-winuser-setwindowlongptrw
    private val SetWindowLongPtrW = library.findOrThrow("SetWindowLongPtrW").let { addr ->
        val descriptor = FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.ADDRESS)
        linker.downcallHandle(addr, descriptor)
    }

    // https://learn.microsoft.com/en-us/windows/win32/api/winuser/nf-winuser-createwindowexw
    private val CreateWindowExW = library.findOrThrow("CreateWindowExW").let { addr ->
        val descriptor = FunctionDescriptor.of(
            ValueLayout.ADDRESS,
            ValueLayout.JAVA_INT.withName("dwExStyle"),
            ValueLayout.ADDRESS.withName("lpClassName"),
            ValueLayout.ADDRESS.withName("lpWindowName"),
            ValueLayout.JAVA_INT.withName("dwStyle"),
            ValueLayout.JAVA_INT.withName("X"),
            ValueLayout.JAVA_INT.withName("Y"),
            ValueLayout.JAVA_INT.withName("nWidth"),
            ValueLayout.JAVA_INT.withName("nHeight"),
            ValueLayout.ADDRESS.withName("hWndParent"),
            ValueLayout.ADDRESS.withName("hMenu"),
            ValueLayout.ADDRESS.withName("hInstance"),
            ValueLayout.ADDRESS.withName("lpParam"),
        )
        linker.downcallHandle(addr, descriptor)
    }

    // https://learn.microsoft.com/en-us/windows/win32/api/winuser/nf-winuser-setlayeredwindowattributes
    private val SetLayeredWindowAttributes = library.findOrThrow("SetLayeredWindowAttributes").let { addr ->
        val descriptor = FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS.withName("hwnd"),
            ValueLayout.JAVA_INT.withName("crKey"),
            ValueLayout.JAVA_BYTE.withName("bAlpha"),
            ValueLayout.JAVA_INT.withName("dwFlags"),
        )
        linker.downcallHandle(addr, descriptor)
    }

    // https://learn.microsoft.com/en-us/windows/win32/api/winuser/nf-winuser-setwindowlongptrw#parameters
    const val GWL_EXSTYLE = -20

    // https://learn.microsoft.com/en-us/windows/win32/winmsg/window-styles
    const val WS_CHILD = 0x40000000L
    const val WS_VISIBLE = 0x10000000L

    // https://learn.microsoft.com/en-us/windows/win32/winmsg/extended-window-styles
    const val WS_EX_LAYERED = 0x00080000L
    const val WS_EX_TRANSPARENT = 0x00000020L
    const val WS_EX_NOPARENTNOTIFY = 0x00000004L
    const val WS_EX_NOREDIRECTIONBITMAP = 0x00200000L

    // https://learn.microsoft.com/en-us/windows/win32/api/winuser/nf-winuser-setlayeredwindowattributes
    const val LWA_ALPHA = 0x2
    const val LWA_COLORKEY = 0x1

    fun getWindowLongPtrW(hwnd: Long, index: Int): Long {
        return (GetWindowLongPtrW.invoke(MemorySegment.ofAddress(hwnd), index) as MemorySegment).address()
    }

    fun setWindowLongPtrW(hwnd: Long, index: Int, newLong: Long): Long {
        return (SetWindowLongPtrW.invoke(MemorySegment.ofAddress(hwnd), index, MemorySegment.ofAddress(newLong)) as MemorySegment).address()
    }

    fun createWindowExW(extendedStyle: Int, className: String, windowName: String, style: Int, x: Int, y: Int, width: Int, height: Int, parent: Long, menu: Long, instance: Long, param: Long): Long {
        return (CreateWindowExW.invoke(
            extendedStyle,
            arena.allocateFrom(className),
            arena.allocateFrom(windowName),
            style, x, y, width, height,
            MemorySegment.ofAddress(parent), MemorySegment.ofAddress(menu), MemorySegment.ofAddress(instance), MemorySegment.ofAddress(param)
        ) as MemorySegment).address()
    }

    fun setLayeredWindowAttributes(hwnd: Long, key: Int, alpha: Byte, flags: Int): Boolean {
        return (SetLayeredWindowAttributes.invoke(MemorySegment.ofAddress(hwnd), key, alpha, flags) as Int) != 0
    }
}
