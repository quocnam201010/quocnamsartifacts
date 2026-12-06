package com.quocnam.client.gui;

import com.quocnam.QuocnamsSandbox;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.function.ToIntFunction;

public final class WeaponHud {
    public record ConditionDisplay(int maxConditions, ToIntFunction<LivingEntity> countConditions) {
    }

    private static final int LEFT_MARGIN = 8;
    private static final int ITEM_SIZE = 16;
    private static final int INDICATOR_GAP = 4;
    private static final int BAR_WIDTH = 50;
    private static final int BAR_HEIGHT = 5;
    private static final int TICKS_PER_CONDITION = 10;
    private static final Identifier BAR_BACKGROUND =
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "green_background_short");
    private static final Identifier BAR_PROGRESS =
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "green_progress_short");

    private final Map<Identifier, ConditionDisplay> displays;
    private Identifier activeWeapon;
    private int targetConditions = -1;
    private double startingConditions;
    private double transitionStartTick;

    public WeaponHud(Map<Identifier, ConditionDisplay> displays) {
        this.displays = Map.copyOf(displays);
    }

    public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || minecraft.gui.screen() != null || minecraft.gui.hud.isHidden()) {
            activeWeapon = null;
            return;
        }

        var heldStack = player.getMainHandItem();
        var weapon = BuiltInRegistries.ITEM.getKey(heldStack.getItem());
        var display = displays.get(weapon);
        if (display == null) {
            activeWeapon = null;
            return;
        }
        if (!weapon.equals(activeWeapon)) {
            activeWeapon = weapon;
            targetConditions = -1;
        }

        int centerY = graphics.guiHeight() / 2;
        graphics.item(player, heldStack, LEFT_MARGIN, centerY - ITEM_SIZE / 2, 0);
        int conditionsMet = display.countConditions().applyAsInt(player);
        int barX = LEFT_MARGIN + ITEM_SIZE + INDICATOR_GAP;
        int barY = centerY - BAR_HEIGHT / 2;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BAR_BACKGROUND, barX, barY, BAR_WIDTH, BAR_HEIGHT);

        double currentTick = minecraft.gui.hud.getGuiTicks() + (double) deltaTracker.getGameTimeDeltaPartialTick(true);
        int fillWidth = (int) Math.round(BAR_WIDTH * animatedConditions(conditionsMet, currentTick)
                / display.maxConditions());
        if (fillWidth > 0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BAR_PROGRESS,
                    BAR_WIDTH, BAR_HEIGHT, 0, 0, barX, barY, fillWidth, BAR_HEIGHT);
        }

        // Alternative numeric indicator
        // graphics.text(minecraft.font, conditionsMet + "/" + display.maxConditions(),
        //         barX, centerY - minecraft.font.lineHeight / 2, 0xFFFFFFFF, true);
    }

    private double animatedConditions(int conditionsMet, double currentTick) {
        if (targetConditions < 0) {
            startingConditions = conditionsMet;
            targetConditions = conditionsMet;
            transitionStartTick = currentTick;
        }

        double distance = targetConditions - startingConditions;
        double elapsedConditions = (currentTick - transitionStartTick) / TICKS_PER_CONDITION;
        double displayedConditions = startingConditions
                + Math.copySign(Math.min(Math.abs(distance), elapsedConditions), distance);
        if (conditionsMet != targetConditions) {
            startingConditions = displayedConditions;
            targetConditions = conditionsMet;
            transitionStartTick = currentTick;
        }

        return displayedConditions;
    }
}
