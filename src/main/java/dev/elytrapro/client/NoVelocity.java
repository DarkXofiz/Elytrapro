package dev.elytrapro.client;

import dev.elytrapro.config.ElytraProConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Velocity (ported from the Nursultan module): server knockback for the local player is dropped.
 * Explosions: the push is removed while block damage, particles and sounds still apply.
 * As in the original, type Cancel and type Grim behave the same.
 */
public final class NoVelocity {
    private NoVelocity() {}

    private static boolean active(ClientPlayerEntity p, ElytraProConfig cfg) {
        if (!cfg.noVelocity || p == null) return false;
        return !(cfg.noVelocityKeepGliding && p.isFallFlying());
    }

    /** True when the velocity packet for the entity with this id should be dropped. */
    public static boolean cancelsKnockback(int entityId) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        return p != null && p.getId() == entityId && active(p, ElytraProConfig.get());
    }

    public static boolean cancelsExplosionPush() {
        ElytraProConfig cfg = ElytraProConfig.get();
        return cfg.noVelocityExplosions && active(MinecraftClient.getInstance().player, cfg);
    }
}
