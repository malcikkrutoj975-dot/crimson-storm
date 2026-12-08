package com.example.crimsonstorm;

import com.example.crimsonstorm.ability.CrimsonTimeStop;
import com.example.crimsonstorm.data.GauntletStateManager;
import com.example.crimsonstorm.item.CrimsonGauntletItem;
import com.example.crimsonstorm.network.CrimsonNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CrimsonStormMod implements ModInitializer {
    public static final String MOD_ID = "crimsonstorm";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item CRIMSON_GAUNTLET = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "crimson_gauntlet"),
            new CrimsonGauntletItem(new Item.Settings().maxCount(1).fireproof().rarity(Rarity.EPIC))
    );

    @Override
    public void onInitialize() {
        CrimsonNetworking.registerPayloads();
        CrimsonNetworking.registerServerReceivers();
        CrimsonTimeStop.init();

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(CRIMSON_GAUNTLET);
        });

        // Sync equipped gauntlets when a player joins or respawns
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            CrimsonNetworking.broadcastEquipSync(server);
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (newPlayer.getServer() != null) {
                CrimsonNetworking.broadcastEquipSync(newPlayer.getServer());
            }
        });

        // Empty-hand punches deal bonus crimson lightning damage when gauntlet is equipped on the arm!
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient && player instanceof ServerPlayerEntity sp && entity instanceof LivingEntity target) {
                if (sp.getMainHandStack().isEmpty() && GauntletStateManager.isEquipped(sp)) {
                    target.damage(sp.getDamageSources().magic(), 8.0f);
                    target.setOnFireFor(3);
                    world.playSound(null, target.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.7f, 1.3f);
                }
            }
            return ActionResult.PASS;
        });

        LOGGER.info("Crimson Storm v6 initialized (Slotless Hand-Mounted Gauntlet + Custom GUI)!");
    }
}
