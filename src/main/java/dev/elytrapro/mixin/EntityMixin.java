package dev.elytrapro.mixin;

import dev.sculk.module.ModuleManager;
import dev.sculk.module.modules.combat.NoVelocity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    /** Velocity module: the knockback the server sends for the local player is dropped. */
    @Inject(method = "setVelocityClient", at = @At("HEAD"), cancellable = true)
    private void elytrapro$dropKnockback(double x, double y, double z, CallbackInfo ci) {
        NoVelocity module = ModuleManager.get(NoVelocity.class);
        if (module != null && module.cancelsKnockback((Entity) (Object) this)) {
            ci.cancel();
        }
    }
}
