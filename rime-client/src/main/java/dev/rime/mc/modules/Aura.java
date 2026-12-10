package dev.rime.mc.modules;

import dev.rime.core.Category;
import dev.rime.core.Module;
import dev.rime.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

/**
 * Attacks the nearest valid target in range once the weapon cooldown is full.
 * No rotation handling: it does not turn toward the target, it only sends the attack.
 */
public final class Aura extends Module {
    private final Setting.Num range = add(new Setting.Num("range", 3.0, 1.0, 6.0));
    private final Setting.Toggle playersOnly = add(new Setting.Toggle("playersonly", true));

    public Aura() { super("Aura", Category.COMBAT); }

    @Override protected void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity me = mc.player;
        if (me == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (me.getAttackCooldownProgress(0.0f) < 1.0f) return;

        LivingEntity best = null;
        double bestDist = range.get();
        for (Entity e : mc.world.getEntities()) {
            if (e == me || !(e instanceof LivingEntity)) continue;
            LivingEntity le = (LivingEntity) e;
            if (!le.isAlive()) continue;
            if (playersOnly.get() && !(le instanceof PlayerEntity)) continue;
            double d = me.distanceTo(le);
            if (d <= bestDist) { best = le; bestDist = d; }
        }
        if (best != null) {
            mc.interactionManager.attackEntity(me, best);
            me.swingHand(Hand.MAIN_HAND);
        }
    }
}
