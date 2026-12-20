package dev.elytrapro.client;

import dev.elytrapro.config.ElytraProConfig;
import dev.elytrapro.util.ElytraUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class AutoElytra {
    private AutoElytra() {}

    /** Space state in the previous tick; wings open only on a fresh press, never while held. */
    private static boolean jumpWasDown;

    /**
     * Runs every client tick. With {@code autoElytra} on and a usable Elytra worn, a fresh Space press
     * INSIDE A COBWEB opens the wings the moment the player is in the air (holding Space never opens them; press again in the air). Shift is never touched. The queued
     * "take off + rocket" from a right click with a rocket is finished in AutoFirework.
     */
    public static void tick(MinecraftClient mc) {
        AutoFirework.tick(mc);

        ClientPlayerEntity p = mc.player;
        boolean down = p != null && mc.options.jumpKey.isPressed();
        boolean fresh = down && !jumpWasDown;
        jumpWasDown = down;
        if (p == null || mc.world == null || mc.currentScreen != null) return;
        if (!ElytraProConfig.get().autoElytra) return;
        if (!fresh) return;
        if (p.isFallFlying() || p.isOnGround()) return;
        // instant wings only inside a cobweb; everywhere else Space is completely vanilla
        if (!ElytraUtil.inCobweb(p)) return;
        // one-block gaps and low ceilings: Space stays vanilla, no instant wings
        if (ElytraUtil.inTightSpace(p)) return;
        ElytraUtil.tryStartGliding(p);
    }
}
