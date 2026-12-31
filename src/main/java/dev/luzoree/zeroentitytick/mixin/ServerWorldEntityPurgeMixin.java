package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.ZeroEntityTick;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Performs real server-side entity removal in an integrated single-player world.
 * The local player is retained. Dropped-item removal is independently controlled
 * by ITEM_RENDER_KILLER so it never degrades into a render-only toggle.
 */
@Mixin(ServerWorld.class)
public abstract class ServerWorldEntityPurgeMixin {
    /** Throttle the fallback sweep; spawn/insertion guards still reject new entities immediately. */
    private int gambitcore$purgeCooldown;
    @Inject(method = "spawnNewEntityAndPassengers(Lnet/minecraft/entity/Entity;)Z",
            at = @At("HEAD"), cancellable = true)
    private void gambitcore$rejectUnwantedEntitySpawns(Entity entity,
            CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ServerPlayerEntity) return;

        boolean removeEntity = ZeroEntityTick.REMOVE_WORLD_ENTITIES
                || (ZeroEntityTick.ITEM_RENDER_KILLER && entity instanceof ItemEntity);
        if (removeEntity) {
            entity.discard();
            cir.setReturnValue(false);
        }
    }

    /**
     * Guard the central insertion method as well: some spawn/load paths do not enter
     * through spawnNewEntityAndPassengers. This closes those bypasses on 1.21.1.
     */
    @Inject(method = "addEntity(Lnet/minecraft/entity/Entity;)Z",
            at = @At("HEAD"), cancellable = true)
    private void gambitcore$rejectEntityInsertion(Entity entity,
            CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ServerPlayerEntity) return;

        boolean removeEntity = ZeroEntityTick.REMOVE_WORLD_ENTITIES
                || (ZeroEntityTick.ITEM_RENDER_KILLER && entity instanceof ItemEntity);
        if (removeEntity) {
            entity.discard();
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tick(Ljava/util/function/BooleanSupplier;)V", at = @At("TAIL"))
    private void gambitcore$purgeLoadedEntities(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        if (!ZeroEntityTick.REMOVE_WORLD_ENTITIES && !ZeroEntityTick.ITEM_RENDER_KILLER) return;
        // Spawn and insertion hooks are immediate, so a fallback sweep every five server
        // ticks is enough to clean pre-existing entities without scanning the world 20x/sec.
        if (gambitcore$purgeCooldown-- > 0) return;
        gambitcore$purgeCooldown = 5;

        ServerWorld world = (ServerWorld) (Object) this;
        List<Entity> purge = null;
        for (Entity entity : world.iterateEntities()) {
            if (entity instanceof ServerPlayerEntity) continue;

            if (ZeroEntityTick.REMOVE_WORLD_ENTITIES
                    || (ZeroEntityTick.ITEM_RENDER_KILLER && entity instanceof ItemEntity)) {
                if (purge == null) purge = new ArrayList<>();
                purge.add(entity);
            }
        }

        // Remove after traversal so the entity manager's backing collection is not
        // mutated while its iterator is active. Avoid allocating when no purge is needed.
        if (purge != null) {
            for (Entity entity : purge) {
                entity.discard();
            }
        }
    }
}
