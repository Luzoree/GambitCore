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

@Mixin(MinecraftClient.class)
public abstract class ShaderGuardClientMixin {
    @Shadow @Final public GameOptions options;
    private static int gambitcore$originalViewDistance = -1;
    private static Boolean gambitcore$originalAo = null;

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void gambitcore$applySafeClientControls(CallbackInfo ci) {
        boolean iris = FabricLoader.getInstance().isModLoaded("iris");
        ZeroEntityTick.SHADER_ACTIVE = iris;
        boolean shaderProtected = ZeroEntityTick.SHADER_GUARD && iris;

        SimpleOption<Integer> distance = options.getViewDistance();
        if (ZeroEntityTick.SMART_CHUNK_CONTROLLER) {
            if (gambitcore$originalViewDistance < 0) gambitcore$originalViewDistance = distance.getValue();
            if (distance.getValue() > 8) distance.setValue(8);
        } else if (gambitcore$originalViewDistance >= 0) {
            distance.setValue(gambitcore$originalViewDistance);
            gambitcore$originalViewDistance = -1;
        }

        SimpleOption<Boolean> ambientOcclusion = options.getAo();
        if (ZeroEntityTick.VANILLA_LIGHTING_CONTROLLER && !shaderProtected) {
            if (gambitcore$originalAo == null) gambitcore$originalAo = ambientOcclusion.getValue();
            ambientOcclusion.setValue(false);
        } else if (gambitcore$originalAo != null) {
            ambientOcclusion.setValue(gambitcore$originalAo);
            gambitcore$originalAo = null;
        }
    }
}
