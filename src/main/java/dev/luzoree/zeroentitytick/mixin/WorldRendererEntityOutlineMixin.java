package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents the entity-outline framebuffer/post-processing path from being scheduled
 * when all entity rendering is disabled. This avoids an otherwise pointless GPU pass.
 */
@Mixin(WorldRenderer.class)
public abstract class WorldRendererEntityOutlineMixin {
    @Inject(method = "canDrawEntityOutlines()Z", at = @At("HEAD"), cancellable = true)
    private void gambitcore$skipUnusedEntityOutlinePass(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroEntityTick.HIDE_ALL_ENTITIES && !ZeroEntityTick.shouldProtectShaderRendering()) {
            cir.setReturnValue(false);
        }
    }
}
