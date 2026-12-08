package com.example.crimsonstorm.client;

import com.example.crimsonstorm.CrimsonStormClient;
import com.example.crimsonstorm.CrimsonStormMod;
import com.example.crimsonstorm.network.CrimsonNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class GauntletScreen extends Screen {
    private float animProgress = 0.0f;

    public GauntletScreen() {
        super(Text.literal("Crimson Storm Gauntlet Interface"));
    }

    @Override
    protected void init() {
        int panelW = 340;
        int panelH = 220;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        // Ability quick-cast & info buttons inside the custom GUI
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("§4⚡ Алый Рывок §7[Активировать]"),
                btn -> {
                    ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(5));
                    this.close();
                }
        ).dimensions(left + 125, top + 45, 195, 22).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("§c🔥 Кровавый Шторм §7[R]"),
                btn -> {
                    ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(1));
                    this.close();
                }
        ).dimensions(left + 125, top + 72, 195, 22).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("§c⚔ Блиц-Шаг §7[G]"),
                btn -> {
                    ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(2));
                    this.close();
                }
        ).dimensions(left + 125, top + 99, 195, 22).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("§4💀 Катаклизм §7[V]"),
                btn -> {
                    ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(3));
                    this.close();
                }
        ).dimensions(left + 125, top + 126, 195, 22).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("§4§l⏳ Остановка Времени 10с §7[X]"),
                btn -> {
                    ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(4));
                    this.close();
                }
        ).dimensions(left + 125, top + 153, 195, 22).build());

        // Prominent button to unequip the gauntlet from the player's arm
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("§c✖ СНЯТЬ ПЕРЧАТКУ С РУКИ"),
                btn -> {
                    ClientPlayNetworking.send(new CrimsonNetworking.AbilityUsePayload(99));
                    this.close();
                }
        ).dimensions(left + 20, top + 185, 300, 24).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        animProgress = Math.min(1.0f, animProgress + delta * 0.15f);

        int panelW = 340;
        int panelH = 220;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        // Outer crimson glow border
        context.fill(left - 3, top - 3, left + panelW + 3, top + panelH + 3, 0xCC990014);
        context.fill(left - 1, top - 1, left + panelW + 1, top + panelH + 1, 0xFFFF1A35);

        // Dark obsidian-crimson gradient background
        context.fillGradient(left, top, left + panelW, top + panelH, 0xEE180408, 0xEE0B0204);

        // Header bar
        context.fillGradient(left, top, left + panelW, top + 30, 0xFF66000E, 0xFF2B0308);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§4§lCRIMSON STORM §8| §cУПРАВЛЕНИЕ ПЕРЧАТКОЙ"),
                left + panelW / 2,
                top + 11,
                0xFFFFFF
        );

        // Left showcase box for the 3D Gauntlet
        int boxLeft = left + 20;
        int boxTop = top + 45;
        int boxW = 92;
        int boxH = 130;
        context.fill(boxLeft - 1, boxTop - 1, boxLeft + boxW + 1, boxTop + boxH + 1, 0xAAFF1A35);
        context.fillGradient(boxLeft, boxTop, boxLeft + boxW, boxTop + boxH, 0xFF24050B, 0xFF120205);

        // Render scaled Gauntlet item inside the showcase box
        context.getMatrices().push();
        context.getMatrices().translate(boxLeft + 46, boxTop + 48, 100);
        context.getMatrices().scale(3.4f, 3.4f, 3.4f);
        context.drawItem(new ItemStack(CrimsonStormMod.CRIMSON_GAUNTLET), -8, -8);
        context.getMatrices().pop();

        boolean equipped = CrimsonStormClient.isLocalPlayerEquipped();
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(equipped ? "§a● НАДЕТА НА РУКУ" : "§7○ НЕ НАДЕТА"),
                boxLeft + boxW / 2,
                boxTop + 92,
                0xFFFFFF
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§8Слоты: §c0/36"),
                boxLeft + boxW / 2,
                boxTop + 108,
                0xAAAAAA
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
