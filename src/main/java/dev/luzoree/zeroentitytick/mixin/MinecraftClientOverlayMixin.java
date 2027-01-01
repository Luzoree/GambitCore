package dev.luzoree.zeroentitytick.mixin;

import dev.luzoree.zeroentitytick.client.ZeroEntityTickConfigScreen;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientOverlayMixin {
    @Inject(method = "tick()V", at = @At("HEAD"))
    private void gambitcore$toggleGameplayOverlay(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_F8) == GLFW.GLFW_PRESS;
        if (down && !gambitcore$f8WasDown && client.world != null) {
            if (client.currentScreen instanceof ZeroEntityTickConfigScreen) {
                client.setScreen(null);
            } else if (client.currentScreen == null) {
                client.setScreen(new ZeroEntityTickConfigScreen(null));
            }
        }
        gambitcore$f8WasDown = down;
    }

    @Unique
    private static boolean gambitcore$f8WasDown;
}
