package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Stops the mob-specific AI and movement phases. The broader WorldEntityTickMixin
 * independently stops the entire non-player entity tick when that master switch is on.
 */
@Mixin(MobEntity.class)
public abstract class MobEntityMixin {
    @Inject(method = "mobTick()V", at = @At("HEAD"), cancellable = true)
    private void gambitcore$stopMobAi(CallbackInfo ci) {
        if (ZeroEntityTick.DISABLE_MOB_TICKS) {
            ci.cancel();
        }
    }

    @Inject(method = "tickMovement()V", at = @At("HEAD"), cancellable = true)
    private void gambitcore$stopMobMovement(CallbackInfo ci) {
        if (ZeroEntityTick.DISABLE_MOB_TICKS) {
            ci.cancel();
        }
    }
}
