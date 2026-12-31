package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

@Mixin(MinecraftClient.class)
public abstract class ShaderGuardClientMixin {
    @Shadow @Final public GameOptions options;

    private static int gambitcore$shaderCheckCooldown;
    private static int gambitcore$originalViewDistance = -1;

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void gambitcore$applySafeClientControls(CallbackInfo ci) {
        // Query Iris' public API periodically instead of treating mere Iris installation
        // as proof that a shader pack is actively rendering. No hard Iris dependency.
        if (gambitcore$shaderCheckCooldown-- <= 0) {
            gambitcore$shaderCheckCooldown = 20;
            ZeroEntityTick.SHADER_ACTIVE = gambitcore$isShaderPackInUse();
        }

        SimpleOption<Integer> distance = options.getViewDistance();
        if (ZeroEntityTick.SMART_CHUNK_CONTROLLER) {
            if (gambitcore$originalViewDistance < 0) {
                gambitcore$originalViewDistance = distance.getValue();
            }
            if (distance.getValue() > 8) distance.setValue(8);
        } else if (gambitcore$originalViewDistance >= 0) {
            distance.setValue(gambitcore$originalViewDistance);
            gambitcore$originalViewDistance = -1;
        }
    }

    private static boolean gambitcore$isShaderPackInUse() {
        if (!FabricLoader.getInstance().isModLoaded("iris")) return false;

        try {
            Class<?> irisApi = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Method getInstance = irisApi.getMethod("getInstance");
            Object instance = getInstance.invoke(null);
            return (Boolean) irisApi.getMethod("isShaderPackInUse").invoke(instance);
        } catch (ReflectiveOperationException | LinkageError exception) {
            // If Iris is present but its API cannot be queried, fail safe: protect shader rendering.
            return true;
        }
    }
}
