package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

/**
 * Detects whether Iris is actively using a shader pack. This class deliberately
 * does not mutate render distance or Sodium settings.
 */
@Mixin(MinecraftClient.class)
public abstract class ShaderGuardClientMixin {
    private static int gambitcore$shaderCheckCooldown;

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void gambitcore$refreshShaderState(CallbackInfo ci) {
        if (gambitcore$shaderCheckCooldown-- <= 0) {
            gambitcore$shaderCheckCooldown = 20;
            ZeroEntityTick.SHADER_ACTIVE = gambitcore$isShaderPackInUse();
        }
    }

    private static boolean gambitcore$isShaderPackInUse() {
        if (!FabricLoader.getInstance().isModLoaded("iris")) return false;

        try {
            Class<?> irisApi = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object instance = irisApi.getMethod("getInstance").invoke(null);
            return (Boolean) irisApi.getMethod("isShaderPackInUse").invoke(instance);
        } catch (ReflectiveOperationException | LinkageError exception) {
            // Fail safe: if Iris is present but its API cannot be queried, protect shader rendering.
            return true;
        }
    }
}
