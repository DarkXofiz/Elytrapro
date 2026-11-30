package dev.elytrapro.mixin;

import dev.sculk.module.ModuleManager;
import dev.sculk.module.modules.combat.NoVelocity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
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
    private Vec3d elytrapro$velocityBeforeExplosion;

    /** Velocity module, explosions: block damage, particles and sounds stay, only the push is removed. */
    @Inject(method = "onExplosion", at = @At("HEAD"))
    private void elytrapro$saveVelocity(ExplosionS2CPacket packet, CallbackInfo ci) {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        this.elytrapro$velocityBeforeExplosion = player != null ? player.getVelocity() : null;
    }

    @Inject(method = "onExplosion", at = @At("TAIL"))
    private void elytrapro$dropExplosionPush(ExplosionS2CPacket packet, CallbackInfo ci) {
        NoVelocity module = ModuleManager.get(NoVelocity.class);
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (module != null && module.cancelsExplosionPush() && player != null
                && this.elytrapro$velocityBeforeExplosion != null) {
            player.setVelocity(this.elytrapro$velocityBeforeExplosion);
        }
        this.elytrapro$velocityBeforeExplosion = null;
    }
}
