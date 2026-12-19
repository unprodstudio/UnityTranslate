package xyz.bluspring.unitytranslate.standalone

import com.mojang.renderpearl.api.device.GpuBackend
import com.mojang.renderpearl.api.device.GpuDebugOptions
import com.mojang.renderpearl.api.device.GpuDevice

class WrappedBackend(val wrapped: GpuBackend, private val windowFlags: Long) : GpuBackend {
    override fun getName(): String = this.wrapped.name
    override fun loadLibrary() = this.wrapped.loadLibrary()
    override fun unloadLibrary() = this.wrapped.unloadLibrary()
    override fun createWindow(title: String?, width: Int, height: Int, flags: Long): Long = this.wrapped.createWindow(title, width, height, flags or windowFlags)
    override fun createDevice(applicationName: String, applicationVersion: Int, debugOptions: GpuDebugOptions): GpuDevice = this.wrapped.createDevice(applicationName, applicationVersion, debugOptions)
}
