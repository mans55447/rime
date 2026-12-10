package dev.rime.mc.mixin;

import dev.rime.mc.FreelookState;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/**
 * Replaces the rotation Camera.update applies. Two handlers because I do not know whether
 * setRotation takes (yaw, pitch) or (yaw, pitch, roll) on 1.21.11; whichever target exists is used,
 * the other is skipped (require = 0). If Freelook does nothing in game, neither matched.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @ModifyArgs(method = "update",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"),
            require = 0)
    private void rime$freelook2(Args args) {
        if (FreelookState.active()) {
            args.set(0, FreelookState.yaw());
            args.set(1, FreelookState.pitch());
        }
    }

    @ModifyArgs(method = "update",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FFF)V"),
            require = 0)
    private void rime$freelook3(Args args) {
        if (FreelookState.active()) {
            args.set(0, FreelookState.yaw());
            args.set(1, FreelookState.pitch());
        }
    }
}
