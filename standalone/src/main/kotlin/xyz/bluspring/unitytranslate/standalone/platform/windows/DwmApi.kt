package xyz.bluspring.unitytranslate.standalone.platform.windows

import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.MemoryLayout
import java.lang.foreign.MemorySegment
import java.lang.foreign.StructLayout
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

// https://learn.microsoft.com/en-us/windows/win32/api/dwmapi/
object DwmApi {
    private val linker = Linker.nativeLinker()
    private val arena = Arena.ofShared()

    private val library = SymbolLookup.libraryLookup("dwmapi.dll", arena)

    // https://learn.microsoft.com/en-us/windows/win32/api/dwmapi/nf-dwmapi-dwmenableblurbehindwindow
    private val DwmEnableBlurBehindWindow = library.findOrThrow("DwmEnableBlurBehindWindow").let { addr ->
        val descriptor = FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, DwmBlurBehind.LAYOUT)
        linker.downcallHandle(addr, descriptor)
    }

    // https://learn.microsoft.com/en-us/windows/win32/api/dwmapi/nf-dwmapi-dwmextendframeintoclientarea
    private val DwmExtendFrameIntoClientArea = library.findOrThrow("DwmExtendFrameIntoClientArea").let { addr ->
        val descriptor = FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, Margins.LAYOUT)
        linker.downcallHandle(addr, descriptor)
    }

    fun enableBlurBehindWindow(hwnd: Long, blurBehind: DwmBlurBehind): Int {
        return (DwmEnableBlurBehindWindow.invoke(MemorySegment.ofAddress(hwnd), blurBehind.segment) as Int)
    }

    fun extendFrameIntoClientArea(hwnd: Long, margins: Margins): Int {
        return (DwmExtendFrameIntoClientArea.invoke(MemorySegment.ofAddress(hwnd), margins.segment) as Int)
    }

    private fun Boolean.toInt(): Int = if (this) 1 else 0

    data class DwmBlurBehind(
        val flags: Int,
        val enable: Boolean? = null,
        val regionBlur: Long? = null,
        val transitionOnMaximized: Boolean? = null,
    ) {
        val segment: MemorySegment = arena.allocate(LAYOUT).apply {
            @Suppress("CanBeVal") // wtf are you talking about IntelliJ

            if (flags and BB_ENABLE.inv() != 0) {
                if (enable != null) {
                    F_ENABLE.set(this, 0L, enable.toInt())
                } else {
                    F_ENABLE.set(this, 0L, 0)
                }
            }

            if (flags and BB_BLUR_REGION.inv() != 0) {
                if (regionBlur != null) {
                    H_RGNBLUR.set(this, 0L, MemorySegment.ofAddress(regionBlur))
                } else {
                    H_RGNBLUR.set(this, 0L, MemorySegment.NULL)
                }
            }

            if (flags and BB_TRANSITION_ON_MAXIMIZED.inv() != 0) {
                if (transitionOnMaximized != null) {
                    F_TRANSITIONONMAXIMIZED.set(this, 0L, transitionOnMaximized.toInt())
                } else {
                    F_TRANSITIONONMAXIMIZED.set(this, 0L, 0)
                }
            }

            DW_FLAGS.set(this, 0L, flags)
        }

        companion object {
            // https://stackoverflow.com/questions/78481795/java-ffm-how-to-link-a-java-object-with-a-c-struct
            // https://learn.microsoft.com/en-us/windows/win32/api/dwmapi/nf-dwmapi-dwmenableblurbehindwindow
            val LAYOUT: StructLayout = MemoryLayout.structLayout(
                ValueLayout.JAVA_INT.withName("dwFlags"),
                ValueLayout.JAVA_INT.withName("fEnable"),
                ValueLayout.ADDRESS.withName("hRgnBlur"), // is this not a struct...? I can't find it if it is...
                ValueLayout.JAVA_INT.withName("fTransitionOnMaximized"),
                MemoryLayout.paddingLayout(4), // welp. i guess we need padding.
            ).withName("_DWM_BLURBEHIND")

            private val DW_FLAGS = LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("dwFlags"))
            private val F_ENABLE = LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("fEnable"))
            private val H_RGNBLUR = LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("hRgnBlur"))
            private val F_TRANSITIONONMAXIMIZED = LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("fTransitionOnMaximized"))

            // https://learn.microsoft.com/en-us/windows/win32/dwm/dwm-bb-constants
            const val BB_ENABLE = 0x1
            const val BB_BLUR_REGION = 0x2
            const val BB_TRANSITION_ON_MAXIMIZED = 0x4
        }
    }

    data class Margins(
        val cxLeftWidth: Int,
        val cxRightWidth: Int,
        val cyTopHeight: Int,
        val cyBottomHeight: Int,
    ) {
        val segment: MemorySegment = arena.allocate(LAYOUT).apply {
            CX_LEFT_WIDTH.set(this, 0L, cxLeftWidth)
            CX_RIGHT_WIDTH.set(this, 0L, cxRightWidth)
            CY_TOP_HEIGHT.set(this, 0L, cyTopHeight)
            CY_BOTTOM_HEIGHT.set(this, 0L, cyBottomHeight)
        }

        companion object {
            // https://stackoverflow.com/questions/78481795/java-ffm-how-to-link-a-java-object-with-a-c-struct
            // https://learn.microsoft.com/en-us/windows/win32/api/uxtheme/ns-uxtheme-margins
            val LAYOUT: StructLayout = MemoryLayout.structLayout(
                ValueLayout.JAVA_INT.withName("cxLeftWidth"),
                ValueLayout.JAVA_INT.withName("cxRightWidth"),
                ValueLayout.JAVA_INT.withName("cyTopHeight"),
                ValueLayout.JAVA_INT.withName("cyBottomHeight"),
            ).withName("_MARGINS")

            private val CX_LEFT_WIDTH = LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("cxLeftWidth"))
            private val CX_RIGHT_WIDTH = LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("cxRightWidth"))
            private val CY_TOP_HEIGHT = LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("cyTopHeight"))
            private val CY_BOTTOM_HEIGHT = LAYOUT.varHandle(MemoryLayout.PathElement.groupElement("cyBottomHeight"))
        }
    }
}
