package dev.rime.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void register(Module m) {
        if (byName(m.name()) != null) throw new IllegalStateException("duplicate module: " + m.name());
        modules.add(m);
    }

    public List<Module> all() { return Collections.unmodifiableList(modules); }

    public Module byName(String name) {
        for (Module m : modules) if (m.name().equalsIgnoreCase(name)) return m;
        return null;
    }

    /** Ticks every enabled module. A module that throws is disabled and reported via onError. */
    public void tick(BiConsumer<Module, RuntimeException> onError) {
        for (Module m : modules) {
            try {
                m.tick();
            } catch (RuntimeException ex) {
                onError.accept(m, ex);
            }
        }
    }

    /** Apply a key edge for one module: hold modules follow the key, others toggle on press. */
    public void keyEdge(Module m, boolean pressed) {
        if (m.holdMode()) m.setEnabled(pressed);
        else if (pressed) m.toggle();
    }

    /** Disable everything (world leave, shutdown). */
    public void disableAll() {
        for (Module m : modules) {
            try { m.setEnabled(false); } catch (RuntimeException ignored) { }
        }
    }
}
