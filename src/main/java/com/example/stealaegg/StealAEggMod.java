package com.example.stealaegg;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class StealAEggMod implements ModInitializer {
    public static final String MOD_ID = "steal_a_egg";

    public static final Item STOLEN_EGG = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "stolen_egg"),
            new Item(new Item.Settings().maxCount(1).rarity(Rarity.EPIC).fireproof())
    );

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0) return;

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (hasStolenEgg(player)) {
                    player.addStatusEffect(new StatusEffectInstance(
                            StatusEffects.GLOWING, 40, 0, false, false, true
                    ));
                    player.sendMessage(
                            Text.literal("§c§lALERT! §e卵を所持中！脱出地点へ向かえ！"),
                            true
                    );
                }
            }
        });
    }

    private boolean hasStolenEgg(ServerPlayerEntity player) {
        for (ItemStack stack : player.getInventory().main) {
            if (stack.isOf(STOLEN_EGG)) return true;
        }
        return player.getOffHandStack().isOf(STOLEN_EGG);
    }
}
