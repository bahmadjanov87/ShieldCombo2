package uz.shieldcombo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class ShieldCombo implements ClientModInitializer {
    private KeyBinding key;
    private LivingEntity target;
    private int delay;

    @Override
    public void onInitializeClient() {
        key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.shieldcombo.start", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.shieldcombo"));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) {
            target = null;
            while (key.wasPressed()) { }
            return;
        }
        if (key.wasPressed()) {
            target = null;
            if (!(mc.targetedEntity instanceof LivingEntity entity) || entity == mc.player) return;
            if (entity.isBlocking()) {
                int axe = find(mc, true);
                if (axe < 0) return;
                equip(mc, axe);
                mc.interactionManager.attackEntity(mc.player, entity);
                mc.player.swingHand(Hand.MAIN_HAND);
                target = entity;
                delay = 5;
            } else {
                int mace = find(mc, false);
                if (mace >= 0) {
                    equip(mc, mace);
                    mc.interactionManager.attackEntity(mc.player, entity);
                    mc.player.swingHand(Hand.MAIN_HAND);
                }
            }
            return;
        }
        if (target != null && --delay <= 0) {
            if (target.isAlive() && mc.targetedEntity == target && mc.player.canSee(target)) {
                int mace = find(mc, false);
                if (mace >= 0) {
                    equip(mc, mace);
                    mc.interactionManager.attackEntity(mc.player, target);
                    mc.player.swingHand(Hand.MAIN_HAND);
                }
            }
            target = null;
        }
    }

    private int find(MinecraftClient mc, boolean axe) {
        for (int i = 0; i < 36; i++) {
            var stack = mc.player.getInventory().getStack(i);
            if (axe ? stack.getItem() instanceof AxeItem : stack.isOf(Items.MACE)) return i;
        }
        return -1;
    }

    private void equip(MinecraftClient mc, int slot) {
        int selected = mc.player.getInventory().selectedSlot;
        if (slot < 9) {
            mc.player.getInventory().selectedSlot = slot;
        } else {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, selected, SlotActionType.SWAP, mc.player);
        }
    }
}
