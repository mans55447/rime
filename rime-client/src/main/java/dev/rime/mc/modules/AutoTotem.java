package dev.rime.mc.modules;

import dev.rime.core.Category;
import dev.rime.core.Module;
import dev.rime.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/** Keeps a totem of undying in the offhand by swapping one in from the inventory. */
public final class AutoTotem extends Module {
    private final Setting.Num delay = add(new Setting.Num("delay", 2, 0, 20));
    private int wait;

    public AutoTotem() { super("AutoTotem", Category.COMBAT); }

    @Override protected void onEnable() { wait = 0; }

    @Override protected void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null) return;
        if (p.currentScreenHandler != p.playerScreenHandler) return; // a container is open
        if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) { wait = delay.getInt(); return; }
        if (wait-- > 0) return;

        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                int screenSlot = i < 9 ? i + 36 : i; // player screen handler: hotbar 36-44, main 9-35
                mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, screenSlot, 40, SlotActionType.SWAP, p);
                wait = delay.getInt();
                return;
            }
        }
    }
}
