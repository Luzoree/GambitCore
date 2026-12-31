package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Single-player integrated-server entity removal.
 * The local server player must remain registered for the world/session to function;
 * its model is hidden by the client render mixin while the first-person hand is rendered
 * by the separate held-item pipeline.
 */
@Mixin(ServerWorld.class)
public abstract class ServerWorldEntityPurgeMixin {
    @Inject(method = "spawnNewEntityAndPassengers(Lnet/minecraft/entity/Entity;)Z",
            at = @At("HEAD"), cancellable = true)
    private void gambitcore$rejectNonPlayerEntitySpawns(Entity entity,
            CallbackInfoReturnable<Boolean> cir) {
        if (ZeroEntityTick.REMOVE_WORLD_ENTITIES && !(entity instanceof ServerPlayerEntity)) {
            entity.discard();
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tick(Ljava/util/function/BooleanSupplier;)V", at = @At("TAIL"))
    private void gambitcore$purgeLoadedEntities(java.util.function.BooleanSupplier shouldKeepTicking,
            CallbackInfo ci) {
        if (!ZeroEntityTick.REMOVE_WORLD_ENTITIES) return;

        ServerWorld world = (ServerWorld) (Object) this;
        for (Entity entity : world.iterateEntities()) {
            if (!(entity instanceof ServerPlayerEntity)) {
                entity.discard();
            }
        }
    }
}