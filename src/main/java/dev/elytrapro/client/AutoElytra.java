package dev.elytrapro.client;

import net.minecraft.client.MinecraftClient;

public final class AutoElytra {
    private AutoElytra() {}

    /**
     * Runs every client tick. Shift and Space are never touched by the mod: no automatic wing
     * opening, no hop, no forced movement. Inside a cobweb you move exactly like vanilla.
     * Only the queued "take off + rocket" from a right click with a rocket is finished here.
     */
    public static void tick(MinecraftClient mc) {
        AutoFirework.tick(mc);
    }
}
