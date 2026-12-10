package dev.rime.mc.mixin;

import dev.rime.mc.FreelookState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While Freelook is on, mouse movement steers the camera instead of the player. */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "changeLookDirection(DD)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void rime$freelookMouse(double dx, double dy, CallbackInfo ci) {
        if (FreelookState.active() && (Object) this instanceof ClientPlayerEntity) {
            FreelookState.mouse(dx, dy);
            ci.cancel();
        }
    }
}
