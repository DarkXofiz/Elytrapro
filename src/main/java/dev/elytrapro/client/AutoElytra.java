package dev.elytrapro.client;

import dev.elytrapro.config.ElytraProConfig;
import dev.elytrapro.util.ElytraUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class AutoElytra {
    private AutoElytra() {}

    /**
     * Runs every client tick. With {@code autoElytra} on and a usable Elytra worn, holding Space
     * opens the wings the moment the player is in the air (on the ground the vanilla jump happens
     * first, the wings open on the next tick). Shift is never touched. The queued
     * "take off + rocket" from a right click with a rocket is finished in AutoFirework.
     */
    public static void tick(MinecraftClient mc) {
        AutoFirework.tick(mc);

        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.currentScreen != null) return;
        if (!ElytraProConfig.get().autoElytra) return;
        if (!mc.options.jumpKey.isPressed()) return;
        if (p.isFallFlying() || p.isOnGround()) return;
        // one-block gaps and low ceilings: Space stays vanilla, no instant wings
        if (ElytraUtil.inTightSpace(p)) return;
        ElytraUtil.tryStartGliding(p);
    }
}
