package com.yourname.cwebplacement;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {

    private static final int BUTTON_WIDTH  = 220;
    private static final int BUTTON_HEIGHT = 20;
    private static final int SPACING       = 28;

    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Cweb Placement"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width  / 2;
        int startY  = this.height / 2 - 58;

        addRenderableWidget(Button.builder(
                        featureText("Cobweb Placement", ModConfig.get().cobwebPlacementEnabled),
                        btn -> {
                            ModConfig.get().cobwebPlacementEnabled = !ModConfig.get().cobwebPlacementEnabled;
                            btn.setMessage(featureText("Cobweb Placement", ModConfig.get().cobwebPlacementEnabled));
                            ModConfig.save();
                        })
                .bounds(centerX - BUTTON_WIDTH / 2, startY, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());

        addRenderableWidget(Button.builder(
                        featureText("No Switch Cooldown", ModConfig.get().noItemSwitchCooldownEnabled),
                        btn -> {
                            ModConfig.get().noItemSwitchCooldownEnabled = !ModConfig.get().noItemSwitchCooldownEnabled;
                            btn.setMessage(featureText("No Switch Cooldown", ModConfig.get().noItemSwitchCooldownEnabled));
                            ModConfig.save();
                        })
                .bounds(centerX - BUTTON_WIDTH / 2, startY + SPACING, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());

        addRenderableWidget(Button.builder(
                        featureText("No Air Mining Penalty", ModConfig.get().noAirMiningPenaltyEnabled),
                        btn -> {
                            ModConfig.get().noAirMiningPenaltyEnabled = !ModConfig.get().noAirMiningPenaltyEnabled;
                            btn.setMessage(featureText("No Air Mining Penalty", ModConfig.get().noAirMiningPenaltyEnabled));
                            ModConfig.save();
                        })
                .bounds(centerX - BUTTON_WIDTH / 2, startY + SPACING * 2, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());

        addRenderableWidget(Button.builder(
                        featureText("Sneak Water Placement", ModConfig.get().waterPlacementEnabled),
                        btn -> {
                            ModConfig.get().waterPlacementEnabled = !ModConfig.get().waterPlacementEnabled;
                            btn.setMessage(featureText("Sneak Water Placement", ModConfig.get().waterPlacementEnabled));
                            ModConfig.save();
                        })
                .bounds(centerX - BUTTON_WIDTH / 2, startY + SPACING * 3, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());

        addRenderableWidget(Button.builder(
                        featureText("No Cobweb Slow", ModConfig.get().noCobwebSlowEnabled),
                        btn -> {
                            ModConfig.get().noCobwebSlowEnabled = !ModConfig.get().noCobwebSlowEnabled;
                            btn.setMessage(featureText("No Cobweb Slow", ModConfig.get().noCobwebSlowEnabled));
                            ModConfig.save();
                        })
                .bounds(centerX - BUTTON_WIDTH / 2, startY + SPACING * 4, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());

        addRenderableWidget(Button.builder(
                        Component.literal("Close"),
                        btn -> onClose())
                .bounds(centerX - 60, startY + SPACING * 6, 120, BUTTON_HEIGHT)
                .build());
    }

    private static Component featureText(String name, boolean enabled) {
        return Component.literal(name + ": ")
                .append(Component.literal(enabled ? "ON" : "OFF")
                        .withColor(enabled ? 0x55FF55 : 0xFF5555));
    }

    // Plain dim overlay instead of the default blurred background: some clients
    // apply their own blur too, and blurring twice in one frame crashes.
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, this.width, this.height, 0xC0101010);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 90, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
