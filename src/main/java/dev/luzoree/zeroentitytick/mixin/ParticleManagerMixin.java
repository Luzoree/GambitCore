package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.Camera;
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
    private void zeroentitytick$disableParticleCreation(ParticleEffect parameters,
            double x, double y, double z, double velocityX, double velocityY, double velocityZ,
            CallbackInfoReturnable<Particle> cir) {
        if (ZeroEntityTick.DISABLE_PARTICLES) {
            cir.setReturnValue(null);
        }
    }

    @Inject(
            method = "addParticle(Lnet/minecraft/client/particle/Particle;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void zeroentitytick$rejectExistingParticle(Particle particle, CallbackInfo ci) {
        if (ZeroEntityTick.DISABLE_PARTICLES) {
            ci.cancel();
        }
    }

    @Inject(
            method = "renderParticles",
            at = @At("HEAD"),
            cancellable = true
    )
    private void zeroentitytick$skipParticleRendering(MatrixStack matrices,
            VertexConsumerProvider.Immediate vertexConsumers,
            LightmapTextureManager lightmapTextureManager, Camera camera,
            float tickDelta, CallbackInfo ci) {
        if (ZeroEntityTick.DISABLE_PARTICLES) {
            ci.cancel();
        }
    }
}
