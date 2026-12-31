package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(
            method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void gambitcore$disableParticleCreation(ParticleEffect parameters,
            double x, double y, double z, double velocityX, double velocityY, double velocityZ,
            CallbackInfoReturnable<Particle> cir) {
        if (ZeroEntityTick.DISABLE_PARTICLES && !ZeroEntityTick.shouldProtectShaderRendering()) {
            cir.setReturnValue(null);
        }
    }

    @Inject(
            method = "addParticle(Lnet/minecraft/client/particle/Particle;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void gambitcore$rejectExistingParticle(Particle particle, CallbackInfo ci) {
        if (ZeroEntityTick.DISABLE_PARTICLES && !ZeroEntityTick.shouldProtectShaderRendering()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "renderParticles(Lnet/minecraft/client/render/LightmapTextureManager;Lnet/minecraft/client/render/Camera;F)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void gambitcore$skipParticleRendering(LightmapTextureManager lightmapTextureManager,
            Camera camera, float tickDelta, CallbackInfo ci) {
        if (ZeroEntityTick.DISABLE_PARTICLES && !ZeroEntityTick.shouldProtectShaderRendering()) {
            ci.cancel();
        }
    }
}
