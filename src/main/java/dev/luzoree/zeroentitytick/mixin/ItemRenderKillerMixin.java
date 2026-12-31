package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class ItemRenderKillerMixin {
    @Inject(method = "render(Lnet/minecraft/entity/Entity;DDDFFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), cancellable = true)
    private void gambitcore$hideDroppedItems(Entity entity, double x, double y, double z, float yaw, float tickDelta,
            net.minecraft.client.util.math.MatrixStack matrices,
            net.minecraft.client.render.VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        if (ZeroEntityTick.ITEM_RENDER_KILLER && entity instanceof ItemEntity && !ZeroEntityTick.HIDE_ALL_ENTITIES
                && !ZeroEntityTick.shouldProtectShaderRendering()) {
            ci.cancel();
        }
    }
}
