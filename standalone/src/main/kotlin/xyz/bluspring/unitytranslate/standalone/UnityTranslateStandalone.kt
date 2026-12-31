package xyz.bluspring.unitytranslate.standalone

import com.mojang.blaze3d.pipeline.MainTarget
import com.mojang.blaze3d.pipeline.PipelineCache
import com.mojang.blaze3d.platform.*
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.renderpearl.api.device.*
import com.mojang.renderpearl.backend.opengl.GlBackend
import com.mojang.renderpearl.backend.vulkan.VulkanBackend
import net.minecraft.client.DeltaTracker
import net.minecraft.client.FramerateLimiter
import net.minecraft.locale.Language
import net.minecraft.util.TimeSource
import net.minecraft.util.Util
import net.minecraft.util.profiling.Profiler
import net.minecraft.util.thread.ReentrantBlockableEventLoop
import org.joml.Vector4f
import org.lwjgl.sdl.*
import org.lwjgl.system.MemoryUtil
import xyz.bluspring.unitytranslate.UnityTranslate
import xyz.bluspring.unitytranslate.api.v2.UnityTranslateApi
import xyz.bluspring.unitytranslate.api.v2.client.gui.screen.UTScreen
import xyz.bluspring.unitytranslate.client.UnityTranslateClient
import xyz.bluspring.unitytranslate.client.gui.LogoTransitionOverlay
import xyz.bluspring.unitytranslate.client.renderer.BatchedGuiRenderer
import xyz.bluspring.unitytranslate.client.renderer.GpuFormat
import xyz.bluspring.unitytranslate.client.renderer.UnityTranslateGui
import xyz.bluspring.unitytranslate.client.renderer.ui.BatchedUIGraphics
import xyz.bluspring.unitytranslate.client.renderer.ui.awt.AWTRenderer
import xyz.bluspring.unitytranslate.shared.HandledException
import xyz.bluspring.unitytranslate.shared.Metadata
import xyz.bluspring.unitytranslate.standalone.input.Mouse
import xyz.bluspring.unitytranslate.standalone.input.SDLEventHandlerUT
import xyz.bluspring.unitytranslate.standalone.platform.SystemPlatform
import xyz.bluspring.unitytranslate.standalone.platform.windows.User32
import xyz.bluspring.unitytranslate.standalone.resources.ShaderManager
import xyz.bluspring.unitytranslate.standalone.resources.StandaloneLanguage
import xyz.bluspring.unitytranslate.standalone.resources.StandalonePackResources
import xyz.bluspring.unitytranslate.standalone.ui.StandaloneScreen
import java.util.*

object UnityTranslateStandalone : ReentrantBlockableEventLoop<Runnable>("UnityTranslate", true), WindowEventHandler {
    val metadata: Metadata
        get() = StandaloneShared.metadata
    val window: Window
    val windowSurface: GpuSurface
    val deltaTracker = DeltaTracker.Timer(20f, 0L) { it }
    val framebuffer: MainTarget
    val sdlEventHandler: SDLEventHandlerUT
    val gameThread: Thread = Thread.currentThread()

    var frameTimeNs: Long = 0

    var screen: UTScreen = StandaloneScreen()
        set(value) {
            field = value
            value.setup(window.guiScaledWidth, window.guiScaledHeight)
        }

    private var running = true

    private var lastWidth = 0
    private var lastHeight = 0

    private fun initBackendSystem(): TimeSource.NanoTimeSource {
        SdlDebug.init()
        SDLInit.SDL_SetAppMetadataProperty(SDLInit.SDL_PROP_APP_METADATA_NAME_STRING, "UnityTranslate")
        SDLInit.SDL_SetAppMetadataProperty(SDLInit.SDL_PROP_APP_METADATA_VERSION_STRING, metadata.version)
        SDLInit.SDL_SetAppMetadataProperty(SDLInit.SDL_PROP_APP_METADATA_IDENTIFIER_STRING, "xyz.bluspring.unitytranslate")
        SDLInit.SDL_SetAppMetadataProperty(SDLInit.SDL_PROP_APP_METADATA_CREATOR_STRING, "BluSpring")
        SDLInit.SDL_SetAppMetadataProperty(SDLInit.SDL_PROP_APP_METADATA_COPYRIGHT_STRING, "Copyright BluSpring")
        SDLInit.SDL_SetAppMetadataProperty(SDLInit.SDL_PROP_APP_METADATA_URL_STRING, "https://bluspring.xyz")
        SDLInit.SDL_SetAppMetadataProperty(SDLInit.SDL_PROP_APP_METADATA_TYPE_STRING, "application")

        SDLHints.SDL_SetHint(SDLHints.SDL_HINT_NO_SIGNAL_HANDLERS, "1")
        SDLHints.SDL_SetHint(SDLHints.SDL_HINT_QUIT_ON_LAST_WINDOW_CLOSE, "0")
        SDLHints.SDL_SetHint(SDLHints.SDL_HINT_MOUSE_FOCUS_CLICKTHROUGH, "1")
        SDLHints.SDL_SetHint(SDLHints.SDL_HINT_ENABLE_SCREEN_KEYBOARD, "0")
        //SDLHints.SDL_SetHint("SDL_IME_IMPLEMENTED_UI", "composition")

        check(SDLInit.SDL_Init(SDLInit.SDL_INIT_VIDEO)) { "Unable to initialize SDL: ${SDLError.SDL_GetError()}" }
        return TimeSource.NanoTimeSource { SDLTimer.SDL_GetTicksNS() }
    }

    init {
        // set up language stuff
        Language.inject(StandaloneLanguage)

        Util.setTimeSource(initBackendSystem())
        Thread.currentThread().name = "UnityTranslate Render Thread"
        RenderSystem.initRenderThread()
        Util.startTimerHackThread()

        var window: Window? = null
        lateinit var device: GpuDevice

        val backends = listOf(
            //VulkanBackend(), // FIXME: transparent windows don't want to fucking work.
            GlBackend(), // fallback to GL if VK dies
        )

        for (backend in backends) {
            try {
                backend.loadLibrary()
                device = backend.createDevice("UnityTranslate", 1, GpuDebugOptions(0, false, false, false, false, false))
                val deviceInfo = device.deviceInfo

                val backend = WrappedBackend(backend,
                    SDLVideo.SDL_WINDOW_TRANSPARENT // transparent background :D
//                    or SDLVideo.SDL_WINDOW_BORDERLESS // Borderless window
                )

                // this fixes window transparency for OpenGL..
                SDLVideo.SDL_GL_SetAttribute(SDLVideo.SDL_GL_ALPHA_SIZE, 8)

                window = Window(this, DisplayData(843, 600, OptionalInt.empty(), OptionalInt.empty(), false), null, false, "UnityTranslate", MonitorManager(), backend,
                    deviceInfo.limits.maxTextureSizeForFormat(GpuFormat.RGBA8_UNORM))
                window.show()

                // MC doesn't do this anymore... so let's do it ourselves!
                SDLVideo.SDL_FlashWindow(window.handle(), SDLVideo.SDL_FLASH_UNTIL_FOCUSED)

                // FIXME: SDL3 only adds in mouse passthrough in SDL 3.6!
                //        Might need to wait for Minecraft 27.1... LWJGL still hasn't released an update.
                //        https://github.com/libsdl-org/SDL/commit/99546321e4e10c3a4cac0e9be733c1305d4e339d
                //        In the meantime, we're gonna do this.
                if (SystemPlatform.current == SystemPlatform.WINDOWS) {
                    val properties = SDLVideo.SDL_GetWindowProperties(window.handle())
                    val hwndPtr = SDLProperties.SDL_GetPointerProperty(properties, SDLVideo.SDL_PROP_WINDOW_WIN32_HWND_POINTER, MemoryUtil.NULL)

                    if (hwndPtr != MemoryUtil.NULL) {
                        // mouse passthrough
                        val original = User32.getWindowLongPtrW(hwndPtr, User32.GWL_EXSTYLE)
                        User32.setWindowLongPtrW(hwndPtr, User32.GWL_EXSTYLE, original or User32.WS_EX_LAYERED
                            //or User32.WS_EX_NOREDIRECTIONBITMAP // this was another one of the transparency experiments.
//                            or User32.WS_EX_TRANSPARENT // this is mouse passthrough
                        )

                        // experiments w/ trying to fix transparency, based on whatever the fuck i can find...
                        // as you can see, every single one of them failed.
                        // only occurs with Vulkan, annoyingly. OpenGL handles it fine.

                        // FIXME: 5 MINUTE LATER ME UPDATE: TURNS OUT THIS IS AN SDL BUG, BUT LWJGL IS STILL ON FUCKING 3.4.22.
                        //        https://github.com/libsdl-org/SDL/commit/f885c1f9faa95a8aa68becc1047171e8373d6f5f
                        if (backend.wrapped is VulkanBackend) {
//                            DwmApi.extendFrameIntoClientArea(hwndPtr, DwmApi.Margins(-1, -1, -1, -1))
//                            DwmApi.enableBlurBehindWindow(hwndPtr, DwmApi.DwmBlurBehind(DwmApi.DwmBlurBehind.BB_ENABLE or DwmApi.DwmBlurBehind.BB_BLUR_REGION, true,
//                                Gdi32.createRectRgn(0, 0, -1, -1)))
//                            val fakeWindowBullshitPtr = User32.createWindowExW((User32.WS_EX_TRANSPARENT or User32.WS_EX_NOPARENTNOTIFY).toInt(), "STATIC", "",
//                                (User32.WS_CHILD or User32.WS_VISIBLE).toInt(), 0, 0, 1, 1,
//                                hwndPtr, 0L, 0L, 0L)
//                            User32.setLayeredWindowAttributes(hwndPtr, 0, 255.toByte(), User32.LWA_ALPHA)
                        }
                    }
                }

                RenderSystem.initRenderer(device)
                UnityTranslate.logger.info("Using graphics backend ${deviceInfo.backendName}, using drivers: ${deviceInfo.driverInfo}")
                UnityTranslate.logger.info("Using graphics device: ${deviceInfo.name} (${deviceInfo.vendorName})")
                UnityTranslate.logger.info("Using graphics device extensions: ${deviceInfo.underlyingExtensions.joinToString(", ")}")

                break
            } catch (e: BackendCreationException) {
                UnityTranslate.logger.error("Failed to create backend ${backend.name}", e)
                window?.close()
                window = null
            }
        }

        if (window == null) {
            throw IllegalStateException("No supported graphics backend was found.")
        }

        this.window = window
        this.windowSurface = device.createSurface(this.window.handle(), { false }, false) // don't touch DXGI!
        this.framebuffer = MainTarget(843, 600)
        this.sdlEventHandler = SDLEventHandlerUT(window)

        try {
            this.window.setIcon(StandalonePackResources, IconSet.RELEASE)
        } catch (e: Throwable) {
            UnityTranslate.logger.error("Couldn't set icon", e)
        }

        this.resizeGui()

        // load shader stuck  // future me: what the fuck was i saying
        RenderSystem.setFallbackPipelineCache(PipelineCache(RenderSystem.getPipelineBuilder(), ShaderManager))

        // now init UT
        this.screen = StandaloneScreen()
    }

    @JvmStatic
    fun init(args: Array<out String>) {
        try {
            UnityTranslate.logger.info("Started UnityTranslate Standalone v${metadata.version} (build hash: ${metadata.buildHash})")

            UnityTranslateApi.instance.registerConfig("${UnityTranslate.MOD_ID}_standalone") {
                string("language_code", StandaloneConfig::languageCode)
            }

            UnityTranslate.init()
            UnityTranslateClient.init()

            StandaloneLanguage.reload()

            while (this.running) {
                try {
                    this.sdlEventHandler.pollEvents() // TODO: RenderSystem.pollEvents
                    this.runTick()
                } catch (e: OutOfMemoryError) {
                    System.gc()
                    UnityTranslate.logger.error("Ran out of memory!", e)

                    throw e
                }
            }

            UnityTranslate.logger.info("Exited from main loop.")
        } catch (e: Throwable) {
            throw HandledException(e)
        }
    }

    private fun runTick() {
        val ticksToDo = this.deltaTracker.advanceGameTime(Util.getMillis())

        for (_ in 0 until ticksToDo.coerceAtMost(10)) {
            UnityTranslateClient.tick()
            this.screen.tick()

            if (!UnityTranslateClient.handledFirstJoin) {
                LogoTransitionOverlay.currentTick = 0
                UnityTranslateClient.handledFirstJoin = true
            }
        }

        if (!this.windowSurface.isAcquired) {
            this.renderFrame()
        }
    }

    private var surfaceIsInvalid = true
    private var windowSurfaceNeedsReconfiguring = true

    private fun renderFrame() {
        if (this.window.shouldClose()) {
            this.stop()
        }

        if (this.lastWidth != this.window.guiScaledWidth || this.lastHeight != this.window.guiScaledHeight) {
            this.framebuffer.resize(this.window.width, this.window.height)
            this.lastWidth = this.window.guiScaledWidth
            this.lastHeight = this.window.guiScaledHeight
        }

        val renderStartTimer = Util.getNanos()
        val profiler = Profiler.get()
        profiler.push("update")
        if ((this.windowSurfaceNeedsReconfiguring || this.windowSurface.isSuboptimal && !this.surfaceIsInvalid) && !this.window.isIconified) {
            val framebufferSize = this.window.queryFramebufferSize()
            val presentMode = GpuSurface.PresentMode.getSupportedVsyncMode(this.windowSurface.supportedPresentModes(), false) // TODO: set up VSync?

            val config = GpuSurface.Configuration(framebufferSize.width, framebufferSize.height, presentMode)

            try {
                this.windowSurface.configure(config)
                this.surfaceIsInvalid = false
                this.windowSurfaceNeedsReconfiguring = false
            } catch (e: SurfaceException) {
                UnityTranslate.logger.warn("Couldn't configure surface to $config", e)
                this.surfaceIsInvalid = true
            }
        }

        if (!this.surfaceIsInvalid) {
            try {
                this.windowSurface.acquireNextTexture()
            } catch (e: SurfaceException) {
                UnityTranslate.logger.warn("Couldn't acquire next surface texture with config ${this.windowSurface.currentConfiguration()}", e)
                this.surfaceIsInvalid = true
                this.windowSurfaceNeedsReconfiguring = true
            }
        }

        this.deltaTracker.advanceRealTime(Util.getMillis())

        // Rendering
        profiler.popPush("submit")
        val graphics = BatchedUIGraphics(BatchedGuiRenderer.DrawLayer.SCREEN)
        val partialTick = this.deltaTracker.getGameTimeDeltaPartialTick(true)
        UnityTranslateGui.submit(graphics, partialTick, Mouse.x, Mouse.y)
        UnityTranslateGui.submitLate(graphics, partialTick)
        this.screen.submit(graphics, partialTick, Mouse.x.toInt(), Mouse.y.toInt())
        graphics.flushLastLayer()

        profiler.popPush("render")
        for (layer in BatchedGuiRenderer.DrawLayer.entries) {
            BatchedGuiRenderer.render(layer)
        }

        profiler.popPush("gpuAsync")
        RenderSystem.executePendingTasks()

        AWTRenderer.resetAllLayers()
        BatchedGuiRenderer.clear()

        // Present to frame
        profiler.popPush("present")
        if (this.windowSurface.isAcquired) {
            val colorTexture = this.framebuffer.colorTextureView
                ?: throw IllegalStateException("Can't blit to screen, color texture doesn't exist yet")

            this.windowSurface.blitFromTexture(RenderSystem.getDevice().createCommandEncoder(), colorTexture)
        }

        this.frameTimeNs = Util.getNanos() - renderStartTimer

        this.framebuffer.colorTexture?.let {
            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(it, Vector4f(0f))
        }

        // Swap
        profiler.popPush("swapBuffers")
        RenderSystem.getDevice().createCommandEncoder().submit()

        if (this.windowSurface.isAcquired) {
            this.windowSurface.present()
        }

        RenderSystem.getDynamicUniforms().reset()

        // Frame limit time
        profiler.popPush("frameLimiter")
        FramerateLimiter.limitDisplayFPS(144)
    }

    fun invalidateSurfaceConfiguration() {
        this.windowSurfaceNeedsReconfiguring = true
    }

    fun stop() {
        this.running = false
        UnityTranslate.logger.info("Stopping!")
    }

    override fun framebufferSizeChanged() {
        this.invalidateSurfaceConfiguration()
        this.resizeGui()
    }

    override fun resizeGui() {
        this.window.guiScale = this.window.calculateScale(2, false) // TODO: make GUI scale configurable
        this.screen.setup(this.window.guiScaledWidth, this.window.guiScaledHeight)
    }

    override fun cursorEntered() {
        Mouse.cursorEntered()
    }

    override fun fullscreenStateChanged(fullscreen: Boolean) {
        TODO("Not yet implemented")
    }

    override fun shouldRun(task: Runnable): Boolean {
        return true
    }

    override fun getRunningThread(): Thread {
        return this.gameThread
    }

    override fun wrapRunnable(runnable: Runnable): Runnable {
        return runnable
    }
}
