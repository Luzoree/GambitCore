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
    @Inject(method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"), cancellable = true)
    public void gambitcore$skipAnimatedScreenBackdrop(DrawContext context, int mouseX, int mouseY,
            float delta, CallbackInfo ci) {
        if (ZeroEntityTick.GUI_ANIMATION_KILLER) ci.cancel();
    }
}
