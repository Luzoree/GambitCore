package dev.luzoree.zeroentitytick.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Overrides the vanilla fog distance after BackgroundRenderer has calculated it.
 * Iris is deliberately left alone to avoid overriding shader-managed fog.
 */
@Mixin(BackgroundRenderer.class)
public abstract class FogKillerMixin {
    @Inject(
            method = "applyFog(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/BackgroundRenderer$FogType;FZF)V",
            at = @At("TAIL")
    )
    private static void gambitcore$removeVanillaFog(Camera camera, BackgroundRenderer.FogType fogType,
            float viewDistance, boolean thickFog, float tickDelta, CallbackInfo ci) {
        if (ZeroEntityTick.FOG_KILLER
                && !(ZeroEntityTick.SHADER_GUARD && ZeroEntityTick.SHADER_ACTIVE)) {
            // Push the fog end far beyond normal world distances instead of cancelling
            // applyFog entirely, which could leave stale fog uniforms from the prior frame.
            RenderSystem.setShaderFogStart(0.0F);
            RenderSystem.setShaderFogEnd(1.0E9F);
        }
    }
}
