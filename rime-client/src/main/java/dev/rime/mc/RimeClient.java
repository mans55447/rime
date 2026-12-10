package dev.rime.mc;

import dev.rime.core.ModuleManager;
import dev.rime.mc.modules.Aura;
import dev.rime.mc.modules.AutoTotem;
import dev.rime.mc.modules.Esp;
import dev.rime.mc.modules.Freelook;
import dev.rime.mc.modules.Fullbright;
import dev.rime.mc.modules.Sprint;
import dev.rime.mc.modules.SusChunks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RimeClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("rime");

    private final ModuleManager manager = new ModuleManager();
    private final KeyInput keys = new KeyInput();
    private final Config config = new Config();
    private boolean inWorld;

    @Override public void onInitializeClient() {
        manager.register(new Sprint());
        manager.register(new Fullbright());
        manager.register(new Freelook());
        manager.register(new Esp());
        manager.register(new SusChunks());
        manager.register(new AutoTotem());
        manager.register(new Aura());
        config.load(manager);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                Commands.register(dispatcher, manager, config));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean now = mc.player != null && mc.world != null;
            if (!now) {
                if (inWorld) { manager.disableAll(); keys.reset(); } // left the world: drop all module state
                inWorld = false;
                return;
            }
            inWorld = true;
            keys.poll(mc, manager);
            manager.tick((m, ex) -> {
                LOG.error("Module {} failed and was disabled", m.name(), ex);
                mc.player.sendMessage(Text.literal("[Rime] " + m.name() + " crashed and was switched off: " + ex), false);
            });
        });
        LOG.info("Rime loaded: {} modules", manager.all().size());
    }
}
