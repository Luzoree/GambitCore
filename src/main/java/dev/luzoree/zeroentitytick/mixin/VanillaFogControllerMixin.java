package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public abstract class VanillaFogControllerMixin {
    @Inject(method = "applyFog(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/BackgroundRenderer$FogType;FZF)V", at = @At("HEAD"), cancellable = true)
    private static void gambitcore$disableVanillaFog(Camera camera, BackgroundRenderer.FogType fogType,
            float viewDistance, boolean thickFog, float tickDelta, CallbackInfo ci) {
        if (ZeroEntityTick.FOG_CONTROLLER && !(ZeroEntityTick.SHADER_GUARD && ZeroEntityTick.SHADER_ACTIVE)) {
            ci.cancel();
        }
    }
}
