package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Entity ground shadows are rendered by a separate dispatcher path.
 * Cancel that path as well as the main entity model render when Entity Render Killer is enabled.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityShadowRenderKillerMixin {
    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void gambitcore$disableEntityShadow(CallbackInfo ci) {
        if (ZeroEntityTick.HIDE_ALL_ENTITIES && !ZeroEntityTick.shouldProtectShaderRendering()) {
            ci.cancel();
        }
    }
}
