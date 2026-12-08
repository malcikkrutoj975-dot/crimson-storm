package com.example.crimsonstorm;

import com.example.crimsonstorm.client.GauntletHandRenderer;
import com.example.crimsonstorm.client.GauntletScreen;
import com.example.crimsonstorm.network.CrimsonNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CrimsonStormClient implements ClientModInitializer {

    private static KeyBinding menuKey;
    private static KeyBinding stormKey;
    private static KeyBinding blitzKey;
    private static KeyBinding cataclysmKey;
    private static KeyBinding timeStopKey;

    public static int clientTimeStopTicks = 0;
    private static final Set<UUID> clientEquippedPlayers = new HashSet<>();

    public static boolean isPlayerEquipped(UUID uuid) {
        return clientEquippedPlayers.contains(uuid);
    }

    public static boolean isLocalPlayerEquipped() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.player != null && clientEquippedPlayers.contains(mc.player.getUuid());
    }

    @Override
    public void onInitializeClient() {
        GauntletHandRenderer.register();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crimsonstorm.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.crimsonstorm.keys"
        ));

        stormKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crimsonstorm.storm",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.crimsonstorm.keys"
        ));

        blitzKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crimsonstorm.blitz",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.crimsonstorm.keys"
        ));

        cataclysmKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crimsonstorm.cataclysm",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "category.crimsonstorm.keys"
        ));

        timeStopKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crimsonstorm.timestop",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                "category.crimsonstorm.keys"
        ));

        ClientPlayNetworking.registerGlobalReceiver(CrimsonNetworking.TimeStopSyncPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                clientTimeStopTicks = payload.remainingTicks();
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(CrimsonNetworking.EquipSyncPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                clientEquippedPlayers.clear();
                for (String s : payload.equippedUuids()) {
                    try {
                        clientEquippedPlayers.add(UUID.fromString(s));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (clientTimeStopTicks > 0) {
                clientTimeStopTicks--;
            }

            if (client.player == null) return;

            while (menuKey.wasPressed()) {
                if (isLocalPlayerEquipped()) {
                    client.setScreen(new GauntletScreen());
                } else {
                    client.player.sendMessage(Text.literal("§7Возьми перчатку в руку и нажми §cПКМ§7, чтобы надеть её!"), true);
                }
            }

            while (stormKey.wasPressed()) {
                ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(1));
            }
            while (blitzKey.wasPressed()) {
                ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(2));
            }
            while (cataclysmKey.wasPressed()) {
                ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(3));
            }
            while (timeStopKey.wasPressed()) {
                ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(4));
            }
        });

        // HUD Overlay: Crimson World Tint during Time Stop + Mini Gauntlet Indicator in bottom-right
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            int w = drawContext.getScaledWindowWidth();
            int h = drawContext.getScaledWindowHeight();

            if (clientTimeStopTicks > 0) {
                drawContext.fill(0, 0, w, h, 0x58B80014);
                drawContext.fill(0, 0, w, 12, 0x8866000A);
                drawContext.fill(0, h - 12, w, h, 0x8866000A);
            }

            if (isLocalPlayerEquipped()) {
                int badgeX = w - 126;
                int badgeY = h - 30;
                drawContext.fill(badgeX - 1, badgeY - 1, w - 5, h - 5, 0xAAFF1A35);
                drawContext.fill(badgeX, badgeY, w - 6, h - 6, 0xCC180408);
                drawContext.drawItem(new ItemStack(CrimsonStormMod.CRIMSON_GAUNTLET), badgeX + 3, badgeY + 4);
                drawContext.drawTextWithShadow(
                        MinecraftClient.getInstance().textRenderer,
                        Text.literal("§4ПЕРЧАТКА §7[C]"),
                        badgeX + 23,
                        badgeY + 8,
                        0xFFFFFF
                );
            }
        });
    }
}
