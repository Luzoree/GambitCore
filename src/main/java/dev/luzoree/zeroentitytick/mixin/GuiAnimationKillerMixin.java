package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class GuiAnimationKillerMixin {
    // Minecraft 1.20.1 exposes Screen.renderBackground(DrawContext), not
    // renderBackground(DrawContext, int, int, float).
    @Inject(
            method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void gambitcore$skipScreenBackdrop(DrawContext context, CallbackInfo ci) {
        if (ZeroEntityTick.GUI_ANIMATION_KILLER) {
            ci.cancel();
        }
    }
}
