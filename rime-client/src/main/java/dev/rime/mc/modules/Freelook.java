package dev.rime.mc.modules;

import dev.rime.core.Category;
import dev.rime.core.Module;
import dev.rime.mc.FreelookState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** Hold the key to look around without turning the player: the real look direction is never changed. */
public final class Freelook extends Module {
    public Freelook() {
        super("Freelook", Category.RENDER);
        bind(342); // LALT, GLFW constant
    }

    @Override public boolean holdMode() { return true; }

    @Override protected void onEnable() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p != null) FreelookState.enable(p.getYaw(), p.getPitch());
    }

    @Override protected void onDisable() { FreelookState.disable(); }
}
