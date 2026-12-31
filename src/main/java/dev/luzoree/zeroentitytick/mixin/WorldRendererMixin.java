package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    @Inject(
            method = "renderWeather(Lnet/minecraft/client/render/LightmapTextureManager;FDDD)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void gambitcore$disableWeather(LightmapTextureManager manager, float tickDelta,
            double cameraX, double cameraY, double cameraZ, CallbackInfo ci) {
        boolean protectShader = ZeroEntityTick.SHADER_GUARD && ZeroEntityTick.SHADER_ACTIVE;
        if (ZeroEntityTick.DISABLE_WEATHER_VISUALS && !protectShader) {
            ci.cancel();
        }
    }

    @Inject(
            method = "renderSky(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void gambitcore$disableSky(Matrix4f positionMatrix, Matrix4f projectionMatrix,
            float tickDelta, Camera camera, boolean thickFog, Runnable fogCallback, CallbackInfo ci) {
        boolean protectShader = ZeroEntityTick.SHADER_GUARD && ZeroEntityTick.SHADER_ACTIVE;
        if (ZeroEntityTick.DISABLE_SKY_AND_CLOUDS && !protectShader) {
            // Preserve the fog setup normally performed by the sky renderer.
            fogCallback.run();
            ci.cancel();
        }
    }

    @Inject(
            method = "renderClouds(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;FDDD)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void gambitcore$disableClouds(MatrixStack matrices, Matrix4f positionMatrix,
            Matrix4f projectionMatrix, float tickDelta, double cameraX,
            double cameraY, double cameraZ, CallbackInfo ci) {
        boolean protectShader = ZeroEntityTick.SHADER_GUARD && ZeroEntityTick.SHADER_ACTIVE;
        if (ZeroEntityTick.DISABLE_SKY_AND_CLOUDS && !protectShader) {
            ci.cancel();
        }
    }
}
