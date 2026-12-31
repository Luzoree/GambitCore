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

import java.util.function.BooleanSupplier;

/**
 * Removes non-player world entities in an integrated single-player world.
 * The server-side player object is intentionally retained: Minecraft needs it
 * for movement, interaction, inventory and world-session state.
 */
@Mixin(ServerWorld.class)
public abstract class ServerWorldEntityPurgeMixin {
    @Inject(method = "spawnNewEntityAndPassengers(Lnet/minecraft/entity/Entity;)Z",
            at = @At("HEAD"), cancellable = true)
    private void gambitcore$rejectNonPlayerEntitySpawns(Entity entity,
            CallbackInfoReturnable<Boolean> cir) {
        if (ZeroEntityTick.REMOVE_WORLD_ENTITIES && !(entity instanceof ServerPlayerEntity)) {
            // Discard before insertion. This does not invoke death/loot-drop logic.
            entity.discard();
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tick(Ljava/util/function/BooleanSupplier;)V", at = @At("TAIL"))
    private void gambitcore$purgeLoadedEntities(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        if (!ZeroEntityTick.REMOVE_WORLD_ENTITIES) return;

        ServerWorld world = (ServerWorld) (Object) this;
        // Discard marks entities for removal without invoking death or loot-drop logic.
        for (Entity entity : world.iterateEntities()) {
            if (!(entity instanceof ServerPlayerEntity)) {
                entity.discard();
            }
        }
    }
}
