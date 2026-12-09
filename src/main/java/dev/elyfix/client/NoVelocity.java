package dev.elyfix.client;

import dev.elyfix.config.ElyFixConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Velocity (ported from the Nursultan module): server knockback for the local player is dropped.
 * Explosions: the push is removed while block damage, particles and sounds still apply.
 * As in the original, type Cancel and type Grim behave the same.
 */
public final class NoVelocity {
    private NoVelocity() {}

    private static boolean active(ClientPlayerEntity p, ElyFixConfig cfg) {
        if (!cfg.noVelocity || p == null) return false;
        return !(cfg.noVelocityKeepGliding && p.isFallFlying());
    }

    /** True when the velocity packet for the entity with this id should be dropped. */
    public static boolean cancelsKnockback(int entityId) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        return p != null && p.getId() == entityId && active(p, ElyFixConfig.get());
    }

    public static boolean cancelsExplosionPush() {
        ElyFixConfig cfg = ElyFixConfig.get();
        return cfg.noVelocityExplosions && active(MinecraftClient.getInstance().player, cfg);
    }
}
