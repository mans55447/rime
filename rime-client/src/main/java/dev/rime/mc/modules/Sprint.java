package dev.rime.mc.modules;

import dev.rime.core.Category;
import dev.rime.core.Module;
import net.minecraft.client.MinecraftClient;

public final class Sprint extends Module {
    public Sprint() { super("Sprint", Category.MOVEMENT); }

    @Override protected void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen == null && mc.options.forwardKey.isPressed()) {
            mc.options.sprintKey.setPressed(true);
        }
    }

    @Override protected void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) mc.options.sprintKey.setPressed(false);
    }
}
