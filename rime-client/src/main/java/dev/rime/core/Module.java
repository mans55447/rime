package dev.rime.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    private final String name;
    private final Category category;
    private final List<Setting> settings = new ArrayList<>();
    private boolean enabled;
    private int keyCode = -1; // GLFW key code, -1 = unbound

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    public String name() { return name; }
    public Category category() { return category; }
    public boolean enabled() { return enabled; }
    public int keyCode() { return keyCode; }
    public void bind(int glfwKey) { keyCode = glfwKey; }
    public List<Setting> settings() { return Collections.unmodifiableList(settings); }

    /** Hold-to-activate modules (like Freelook) follow their key instead of toggling. */
    public boolean holdMode() { return false; }

    public Setting setting(String settingName) {
        for (Setting s : settings) if (s.name().equalsIgnoreCase(settingName)) return s;
        return null;
    }

    protected <S extends Setting> S add(S s) {
        settings.add(s);
        return s;
    }

    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean on) {
        if (on == enabled) return;
        enabled = on;
        try {
            if (on) onEnable(); else onDisable();
        } catch (RuntimeException ex) {
            enabled = false;
            throw ex;
        }
    }

    /** Called every client tick while a world is loaded and the module is enabled. */
    public final void tick() {
        if (!enabled) return;
        try {
            onTick();
        } catch (RuntimeException ex) {
            // One broken module must not take the client down: switch it off, report to the caller.
            enabled = false;
            try { onDisable(); } catch (RuntimeException ignored) { }
            throw ex;
        }
    }

    protected void onEnable() {}
    protected void onDisable() {}
    protected void onTick() {}
}
