package dev.elyfix.mixin;

import dev.elyfix.client.NoVelocity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Unique
    private Vec3d elyfix$savedVelocity;

    /** Knockback: the server velocity packet for the local player is dropped. */
    @Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true)
    private void elyfix$noKnockback(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        if (NoVelocity.cancelsKnockback(packet.getId())) ci.cancel();
    }

    /** Explosions: remember the velocity before the packet, give it back afterwards. */
    @Inject(method = "onExplosion", at = @At("HEAD"))
    private void elyfix$explosionBefore(ExplosionS2CPacket packet, CallbackInfo ci) {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        elyfix$savedVelocity = p != null && NoVelocity.cancelsExplosionPush() ? p.getVelocity() : null;
    }

    @Inject(method = "onExplosion", at = @At("TAIL"))
    private void elyfix$explosionAfter(ExplosionS2CPacket packet, CallbackInfo ci) {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (elyfix$savedVelocity != null && p != null) p.setVelocity(elyfix$savedVelocity);
        elyfix$savedVelocity = null;
    }
}
