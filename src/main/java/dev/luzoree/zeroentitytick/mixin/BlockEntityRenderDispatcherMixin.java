package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @Inject(
            method = "renderEntity(Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;II)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private <E extends BlockEntity> void gambitcore$hideBlockEntity(E blockEntity,
            MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay,
            CallbackInfoReturnable<Boolean> cir) {
        if (ZeroEntityTick.HIDE_BLOCK_ENTITIES && !ZeroEntityTick.shouldProtectShaderRendering()) {
            cir.setReturnValue(false);
        }
    }
}
