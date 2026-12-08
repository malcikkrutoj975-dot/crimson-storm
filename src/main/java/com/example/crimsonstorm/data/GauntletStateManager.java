package com.example.crimsonstorm.data;

import com.example.crimsonstorm.CrimsonStormMod;
import com.example.crimsonstorm.network.CrimsonNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class GauntletStateManager extends PersistentState {
    private final Set<UUID> equippedPlayers = new HashSet<>();

    public static final Type<GauntletStateManager> TYPE = new Type<>(
            GauntletStateManager::new,
            GauntletStateManager::fromNbt,
            null
    );

    public static GauntletStateManager getServerState(MinecraftServer server) {
        PersistentStateManager manager = server.getWorld(World.OVERWORLD).getPersistentStateManager();
        GauntletStateManager state = manager.getOrCreate(TYPE, "crimson_storm_gauntlets");
        state.markDirty();
        return state;
    }

    public static GauntletStateManager fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        GauntletStateManager state = new GauntletStateManager();
        for (String key : nbt.getKeys()) {
            if (nbt.getBoolean(key)) {
                try {
                    state.equippedPlayers.add(UUID.fromString(key));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        for (UUID uuid : equippedPlayers) {
            nbt.putBoolean(uuid.toString(), true);
        }
        return nbt;
    }

    public boolean hasGauntletEquipped(UUID uuid) {
        return equippedPlayers.contains(uuid);
    }

    public static boolean isEquipped(ServerPlayerEntity player) {
        if (player.getServer() == null) return false;
        return getServerState(player.getServer()).hasGauntletEquipped(player.getUuid());
    }

    public static void equipFromHand(ServerPlayerEntity player, ItemStack stack) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        GauntletStateManager state = getServerState(server);
        if (state.hasGauntletEquipped(player.getUuid())) {
            player.sendMessage(Text.literal("§cАвтомейл уже установлен на правую руку! Нажми [C], чтобы открыть меню."), true);
            return;
        }

        stack.decrement(1);
        state.equippedPlayers.add(player.getUuid());
        state.markDirty();

        player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE.value(), SoundCategory.PLAYERS, 1.2f, 0.75f);
        player.sendMessage(Text.literal("§4§lБАГРОВЫЙ АВТОМЕЙЛ УСТАНОВЛЕН НА РУКУ! §7Нажми §c[C] §7для интерфейса."), true);
        CrimsonNetworking.broadcastEquipSync(server);
    }

    public static void unequipToInventory(ServerPlayerEntity player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        GauntletStateManager state = getServerState(server);
        if (!state.hasGauntletEquipped(player.getUuid())) {
            player.sendMessage(Text.literal("§7На руке сейчас нет автомейла."), true);
            return;
        }

        state.equippedPlayers.remove(player.getUuid());
        state.markDirty();

        ItemStack gauntlet = new ItemStack(CrimsonStormMod.CRIMSON_GAUNTLET);
        if (!player.getInventory().insertStack(gauntlet)) {
            player.dropItem(gauntlet, false);
        }

        player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), SoundCategory.PLAYERS, 1.0f, 0.7f);
        player.sendMessage(Text.literal("§cАвтомейл снят с руки и возвращён в инвентарь."), true);
        CrimsonNetworking.broadcastEquipSync(server);
    }

    public Set<UUID> getAllEquipped() {
        return equippedPlayers;
    }
}
