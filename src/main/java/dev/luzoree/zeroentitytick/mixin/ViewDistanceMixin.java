package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Caps effective render distance without changing the user's saved slider value. */
@Mixin(GameOptions.class)
public abstract class ViewDistanceMixin {
    @Inject(method = "getClampedViewDistance", at = @At("RETURN"), cancellable = true)
    private void gambitcore$capViewDistance(CallbackInfoReturnable<Integer> cir) {
        if (ZeroEntityTick.SMART_CHUNK_CONTROLLER && cir.getReturnValue() > 8) {
            cir.setReturnValue(8);
        }
    }
}