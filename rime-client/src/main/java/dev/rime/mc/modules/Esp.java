package dev.rime.mc.modules;

import dev.rime.core.Category;
import dev.rime.core.Module;
import dev.rime.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * Entity ESP through the vanilla glow outline (visible through walls). No custom rendering, so it does not
 * depend on the 1.21.10+ render redesign. The glow flag is re-applied every tick; the original flag of
 * each touched entity is restored on disable.
 */
public final class Esp extends Module {
    private final Setting.Toggle players = add(new Setting.Toggle("players", true));
    private final Setting.Toggle monsters = add(new Setting.Toggle("monsters", false));
    private final Setting.Toggle items = add(new Setting.Toggle("items", false));
    private final Setting.Num range = add(new Setting.Num("range", 128, 8, 512));

    private final Map<Integer, Boolean> original = new HashMap<>();
    private ClientWorld lastWorld;

    public Esp() { super("ESP", Category.RENDER); }

    @Override protected void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld world = mc.world;
        ClientPlayerEntity me = mc.player;
        if (world == null || me == null) return;
        if (world != lastWorld) { original.clear(); lastWorld = world; }

        double r2 = range.get() * range.get();
        for (Entity e : world.getEntities()) {
            if (e == me) continue;
            boolean want = wants(e) && me.squaredDistanceTo(e) <= r2;
            if (want) {
                original.putIfAbsent(e.getId(), e.isGlowing());
                if (!e.isGlowing()) e.setGlowing(true);
            } else {
                restore(e);
            }
        }
    }

    private boolean wants(Entity e) {
        if (e instanceof PlayerEntity) return players.get();
        if (e instanceof Monster) return monsters.get();
        if (e instanceof ItemEntity) return items.get();
        return false;
    }

    private void restore(Entity e) {
        Boolean was = original.remove(e.getId());
        if (was != null) e.setGlowing(was);
    }

    @Override protected void onDisable() {
        ClientWorld world = MinecraftClient.getInstance().world;
        if (world != null && world == lastWorld) {
            for (Entity e : world.getEntities()) restore(e);
        }
        original.clear();
    }
}
