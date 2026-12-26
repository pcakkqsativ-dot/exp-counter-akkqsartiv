package de.xpbottles;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class XpBottlesClient implements ClientModInitializer {
    // 1 Flasche gibt im Schnitt 7 XP, Reparatur (Mending) macht daraus 2 Haltbarkeit pro XP
    private static final int DURABILITY_PER_BOTTLE = 14;

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.of("xpbottles", "hud"), (context, tickCounter) -> render(context));
    }

    private void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        int x = 4;
        int y = 4;
        int total = 0;

        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (stack.isEmpty() || !stack.isDamageable()) continue;

            int damage = stack.getDamage();
            int bottles = (damage + DURABILITY_PER_BOTTLE - 1) / DURABILITY_PER_BOTTLE;

            String text;
            int color;
            if (damage == 0) {
                text = "voll";
                color = 0xFF55FF55;
            } else if (hasMending(stack)) {
                text = "~" + bottles + " Flaschen";
                color = 0xFFFFFFFF;
                total += bottles;
            } else {
                text = "kein Mending";
                color = 0xFFFF5555;
            }

            context.drawItem(stack, x, y);
            context.drawTextWithShadow(client.textRenderer, text, x + 20, y + 4, color);
            y += 18;
        }

        if (total > 0) {
            context.drawTextWithShadow(client.textRenderer, "Gesamt: ~" + total, x, y + 4, 0xFFFFFF55);
        }
    }

    private boolean hasMending(ItemStack stack) {
        return stack.getEnchantments().getEnchantments().stream()
                .anyMatch(entry -> entry.matchesKey(Enchantments.MENDING));
    }
}
