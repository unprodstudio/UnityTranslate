package xyz.bluspring.unitytranslate.standalone.platform.windows

import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

object Gdi32 {
    private val linker = Linker.nativeLinker()
    private val arena = Arena.ofShared()

    private val library = SymbolLookup.libraryLookup("gdi32.dll", arena)

    private val CreateRectRgn = library.findOrThrow("CreateRectRgn").let { addr ->
        val descriptor = FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT)
        linker.downcallHandle(addr, descriptor)
    }

    fun createRectRgn(x1: Int, y1: Int, x2: Int, y2: Int): Long {
        return (CreateRectRgn.invoke(x1, y1, x2, y2) as MemorySegment).address()
    }
}
