package dev.rime.mc;

import dev.rime.core.Module;
import dev.rime.core.ModuleManager;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/** Polls bound keys straight from GLFW once per tick (no vanilla KeyBinding registration). */
public final class KeyInput {
    private final Map<Module, Boolean> was = new HashMap<>();

    public void poll(MinecraftClient mc, ModuleManager manager) {
        long window = mc.getWindow().getHandle();
        boolean typing = mc.currentScreen != null; // chat, menus: treat every key as released
        for (Module m : manager.all()) {
            boolean down = !typing && m.keyCode() >= 0 && GLFW.glfwGetKey(window, m.keyCode()) == GLFW.GLFW_PRESS;
            boolean prev = was.getOrDefault(m, false);
            if (down != prev) {
                was.put(m, down);
                manager.keyEdge(m, down);
            }
        }
    }

    public void reset() { was.clear(); }
}
