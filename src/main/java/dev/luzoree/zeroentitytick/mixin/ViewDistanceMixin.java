package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Caps effective render distance for the mobile max-FPS profile without rewriting
 * the user's saved slider value. The target is intentionally 2 chunks.
 */
@Mixin(GameOptions.class)
public abstract class ViewDistanceMixin {
    @Inject(method = "getClampedViewDistance()I", at = @At("RETURN"), cancellable = true)
    private void gambitcore$capEffectiveViewDistance(CallbackInfoReturnable<Integer> cir) {
        if (ZeroEntityTick.STFU_COBRA_MODE && cir.getReturnValue() > 1) {
            cir.setReturnValue(1);
        } else if (ZeroEntityTick.SMART_CHUNK_CONTROLLER && cir.getReturnValue() > 2) {
            cir.setReturnValue(2);
        }
    }
}
