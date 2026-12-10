package dev.rime.mc.modules;

import dev.rime.core.Category;
import dev.rime.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Client-side night vision (the server is never told). Re-applied if the server clears it. */
public final class Fullbright extends Module {
    private boolean applied;

    public Fullbright() { super("Fullbright", Category.RENDER); }

    @Override protected void onTick() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return;
        if (!p.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0));
            applied = true;
        }
    }

    @Override protected void onDisable() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p != null && applied) p.removeStatusEffect(StatusEffects.NIGHT_VISION);
        applied = false;
    }
}
