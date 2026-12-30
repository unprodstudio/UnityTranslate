package xyz.bluspring.unitytranslate.standalone.transformer;

import com.mojang.blaze3d.platform.Window;
import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.COverride;
import xyz.bluspring.unitytranslate.standalone.UnityTranslateStandalone;

/**
 * For some reason, Blaze3D windows still retain a reference to Minecraft... Need to clear that out.
 */
@CTransformer(Window.class)
public abstract class WindowTransform {
    @CShadow
    private boolean iconified;

    @CShadow
    private void updateWindowMouseGrab() {}

    @COverride
    private void refreshMouseState() {
        this.updateWindowMouseGrab();
    }

    @COverride
    private void onIconified(final boolean iconified) {
        this.iconified = iconified;
        UnityTranslateStandalone.INSTANCE.invalidateSurfaceConfiguration();
    }
}
