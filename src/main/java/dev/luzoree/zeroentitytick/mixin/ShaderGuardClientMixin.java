package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class ShaderGuardClientMixin {
    @Shadow @Final public GameOptions options;
    @Shadow private int itemUseCooldown;

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void gambitcore$applySafeClientControls(CallbackInfo ci) {
        boolean iris = FabricLoader.getInstance().isModLoaded("iris");
        ZeroEntityTick.SHADER_ACTIVE = iris;

        if (ZeroEntityTick.SMART_CHUNK_CONTROLLER) {
            SimpleOption<Integer> distance = options.getViewDistance();
            int current = distance.getValue();
            if (current > 8) distance.setValue(8);
        }

        if (ZeroEntityTick.VANILLA_LIGHTING_CONTROLLER && !(ZeroEntityTick.SHADER_GUARD && iris)) {
            options.getAo().setValue(false);
        }
    }
}
