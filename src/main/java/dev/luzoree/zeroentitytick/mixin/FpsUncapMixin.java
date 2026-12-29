package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Removes Minecraft's own frame limiter while preserving the user's VSync preference
 * for restoration when the feature is switched off.
 */
@Mixin(MinecraftClient.class)
public abstract class FpsUncapMixin {
    @Shadow @Final public GameOptions options;

    private static Boolean gambitcore$originalVsync = null;

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void gambitcore$applyUncappedVsync(CallbackInfo ci) {
        if (ZeroEntityTick.FPS_LIMIT_BYPASS) {
            if (gambitcore$originalVsync == null) {
                gambitcore$originalVsync = options.getEnableVsync().getValue();
            }
            if (options.getEnableVsync().getValue()) {
                options.getEnableVsync().setValue(false);
            }
        } else if (gambitcore$originalVsync != null) {
            options.getEnableVsync().setValue(gambitcore$originalVsync);
            gambitcore$originalVsync = null;
        }
    }

    @Inject(method = "getFramerateLimit()I", at = @At("HEAD"), cancellable = true)
    private void gambitcore$removeVanillaFpsCap(CallbackInfoReturnable<Integer> cir) {
        if (ZeroEntityTick.FPS_LIMIT_BYPASS) {
            cir.setReturnValue(Integer.MAX_VALUE);
        }
    }
}
