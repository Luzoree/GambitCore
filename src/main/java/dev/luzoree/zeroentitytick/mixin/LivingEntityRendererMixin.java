package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Redirect(
            method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/model/EntityModel;animateModel(Lnet/minecraft/entity/Entity;FFF)V"
            )
    )
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void gambitcore$skipLivingAnimateModel(EntityModel model, Entity entity,
            float limbAngle, float limbDistance, float tickDelta) {
        if (!ZeroEntityTick.DISABLE_LIVING_ANIMATIONS || ZeroEntityTick.shouldProtectShaderRendering()) {
            model.animateModel(entity, limbAngle, limbDistance, tickDelta);
        }
    }

    @Redirect(
            method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/model/EntityModel;setAngles(Lnet/minecraft/entity/Entity;FFFFF)V"
            )
    )
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void gambitcore$skipLivingSetAngles(EntityModel model, Entity entity,
            float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        if (!ZeroEntityTick.DISABLE_LIVING_ANIMATIONS || ZeroEntityTick.shouldProtectShaderRendering()) {
            model.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
        }
    }
}
