package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.sound.MusicTracker;
import net.minecraft.sound.MusicSound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicTracker.class)
public abstract class MusicTrackerMixin {
    @Shadow
    public abstract void stop();

    @Inject(method = "play(Lnet/minecraft/sound/MusicSound;)V", at = @At("HEAD"), cancellable = true)
    private void gambitcore$blockMusicStart(MusicSound sound, CallbackInfo ci) {
        if (ZeroEntityTick.DISABLE_MUSIC) {
            ci.cancel();
        }
    }

    @Inject(method = "tick()V", at = @At("HEAD"), cancellable = true)
    private void gambitcore$stopCurrentMusic(CallbackInfo ci) {
        if (ZeroEntityTick.DISABLE_MUSIC) {
            this.stop();
            ci.cancel();
        }
    }
}
