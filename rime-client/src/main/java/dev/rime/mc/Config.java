package dev.rime.mc;

import dev.rime.core.Module;
import dev.rime.core.ModuleManager;
import dev.rime.core.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** config/rime.properties: "<Module>.key" and "<Module>.<setting>". Enabled state is never saved. */
public final class Config {
    private final Path path = FabricLoader.getInstance().getConfigDir().resolve("rime.properties");

    public void load(ModuleManager manager) {
        if (!Files.exists(path)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException e) {
            RimeClient.LOG.warn("Could not read {}: {}", path, e.toString());
            return;
        }
        for (Module m : manager.all()) {
            String key = p.getProperty(m.name() + ".key");
            if (key != null) {
                int code = dev.rime.core.KeyNames.parse(key);
                if (code != -2) m.bind(code);
            }
            for (Setting s : m.settings()) {
                String v = p.getProperty(m.name() + "." + s.name());
                if (v != null) s.parse(v);
            }
        }
    }

    public void save(ModuleManager manager) {
        Properties p = new Properties();
        for (Module m : manager.all()) {
            p.setProperty(m.name() + ".key", dev.rime.core.KeyNames.name(m.keyCode()));
            for (Setting s : m.settings()) p.setProperty(m.name() + "." + s.name(), s.text());
        }
        try {
            Files.createDirectories(path.getParent());
            try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                p.store(w, "Rime");
            }
        } catch (IOException e) {
            RimeClient.LOG.warn("Could not write {}: {}", path, e.toString());
        }
    }
}
