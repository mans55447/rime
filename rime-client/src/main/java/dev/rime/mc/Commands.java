package dev.rime.mc;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.rime.core.KeyNames;
import dev.rime.core.Module;
import dev.rime.core.ModuleManager;
import dev.rime.core.Setting;
import dev.rime.mc.modules.SusChunks;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * /rime list | toggle <module> | bind <module> <key> | set <module> <setting> <value> | chunks
 * (No ClickGUI or HUD yet - see README.)
 */
public final class Commands {
    private Commands() {}

    private static void say(FabricClientCommandSource s, String msg) { s.sendFeedback(Text.literal("[Rime] " + msg)); }

    public static void register(CommandDispatcher<FabricClientCommandSource> d, ModuleManager mm, Config config) {
        d.register(ClientCommandManager.literal("rime")
            .then(ClientCommandManager.literal("list").executes(c -> {
                for (Module m : mm.all()) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(m.enabled() ? "[on]  " : "[off] ").append(m.name())
                      .append("  key=").append(KeyNames.name(m.keyCode()));
                    for (Setting st : m.settings()) sb.append("  ").append(st.name()).append('=').append(st.text());
                    say(c.getSource(), sb.toString());
                }
                return 1;
            }))
            .then(ClientCommandManager.literal("toggle")
                .then(ClientCommandManager.argument("module", StringArgumentType.word())
                    .suggests((ctx, b) -> CommandSource.suggestMatching(names(mm), b))
                    .executes(c -> {
                        Module m = mm.byName(StringArgumentType.getString(c, "module"));
                        if (m == null) { say(c.getSource(), "unknown module"); return 0; }
                        m.toggle();
                        say(c.getSource(), m.name() + (m.enabled() ? " on" : " off"));
                        return 1;
                    })))
            .then(ClientCommandManager.literal("bind")
                .then(ClientCommandManager.argument("module", StringArgumentType.word())
                    .suggests((ctx, b) -> CommandSource.suggestMatching(names(mm), b))
                    .then(ClientCommandManager.argument("key", StringArgumentType.word()).executes(c -> {
                        Module m = mm.byName(StringArgumentType.getString(c, "module"));
                        if (m == null) { say(c.getSource(), "unknown module"); return 0; }
                        int code = KeyNames.parse(StringArgumentType.getString(c, "key"));
                        if (code == -2) { say(c.getSource(), "key not understood (A-Z, 0-9, F1-F12, LALT, RSHIFT, TAB, ... or none)"); return 0; }
                        m.bind(code);
                        config.save(mm);
                        say(c.getSource(), m.name() + " bound to " + KeyNames.name(code));
                        return 1;
                    }))))
            .then(ClientCommandManager.literal("set")
                .then(ClientCommandManager.argument("module", StringArgumentType.word())
                    .suggests((ctx, b) -> CommandSource.suggestMatching(names(mm), b))
                    .then(ClientCommandManager.argument("setting", StringArgumentType.word())
                        .then(ClientCommandManager.argument("value", StringArgumentType.word()).executes(c -> {
                            Module m = mm.byName(StringArgumentType.getString(c, "module"));
                            if (m == null) { say(c.getSource(), "unknown module"); return 0; }
                            Setting st = m.setting(StringArgumentType.getString(c, "setting"));
                            if (st == null) { say(c.getSource(), "unknown setting"); return 0; }
                            if (!st.parse(StringArgumentType.getString(c, "value"))) { say(c.getSource(), "invalid value"); return 0; }
                            config.save(mm);
                            say(c.getSource(), m.name() + "." + st.name() + " = " + st.text());
                            return 1;
                        })))))
            .then(ClientCommandManager.literal("chunks").executes(c -> {
                Module m = mm.byName("SusChunks");
                MinecraftClient mc = MinecraftClient.getInstance();
                if (!(m instanceof SusChunks) || mc.player == null) return 0;
                List<SusChunks.Hit> hits = ((SusChunks) m).hitsNear(mc.player.getBlockPos().getX(), mc.player.getBlockPos().getZ());
                if (hits.isEmpty()) { say(c.getSource(), "no sus chunks found yet (is SusChunks on?)"); return 1; }
                int n = 0;
                for (SusChunks.Hit h : hits) {
                    say(c.getSource(), h.blockX() + ", " + h.blockZ() + "  score " + h.score + "  (" + h.storage + " storage)");
                    if (++n >= 15) break;
                }
                return 1;
            })));
    }

    private static List<String> names(ModuleManager mm) {
        List<String> out = new ArrayList<>();
        for (Module m : mm.all()) out.add(m.name());
        return out;
    }
}
