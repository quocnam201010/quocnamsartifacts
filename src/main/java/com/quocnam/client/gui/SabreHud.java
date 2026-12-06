package com.quocnam.client.gui;

import com.quocnam.QuocnamsSandbox;
import com.quocnam.items.weapons.SabreConditions;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class SabreHud {
    private static final int LEFT_MARGIN = 8;
    private static final int ITEM_SIZE = 16;
    private static final int INDICATOR_GAP = 4;
    private static final int BAR_WIDTH = 50;
    private static final int BAR_HEIGHT = 5;
    private static final int CONDITION_COUNT = 2;
    private static final int TICKS_PER_CONDITION = 10;
    private static final Identifier BAR_BACKGROUND =
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "green_background_short");
    private static final Identifier BAR_PROGRESS =
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "green_progress_short");

    private static int targetConditions = -1;
    private static double startingConditions;
    private static double transitionStartTick;

    private SabreHud() {
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || minecraft.gui.screen() != null || minecraft.gui.hud.isHidden()
                || !SabreConditions.isHoldingSabre(player)) {
            targetConditions = -1;
            return;
        }

        int centerY = graphics.guiHeight() / 2;
        graphics.item(player, player.getMainHandItem(), LEFT_MARGIN, centerY - ITEM_SIZE / 2, 0);
        int conditionsMet = SabreConditions.evaluate(player).count();
        int barX = LEFT_MARGIN + ITEM_SIZE + INDICATOR_GAP;
        int barY = centerY - BAR_HEIGHT / 2;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BAR_BACKGROUND, barX, barY, BAR_WIDTH, BAR_HEIGHT);

        double currentTick = minecraft.gui.hud.getGuiTicks() + (double) deltaTracker.getGameTimeDeltaPartialTick(true);
        int fillWidth = animatedFillWidth(conditionsMet, currentTick);
        if (fillWidth > 0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BAR_PROGRESS,
                    BAR_WIDTH, BAR_HEIGHT, 0, 0, barX, barY, fillWidth, BAR_HEIGHT);
        }

        // Alternative numeric indicator
        // graphics.text(minecraft.font, conditionsMet + "/" + CONDITION_COUNT,
        //         barX, centerY - minecraft.font.lineHeight / 2, 0xFFFFFFFF, true);
    }

    private static int animatedFillWidth(int conditionsMet, double currentTick) {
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

        return (int) Math.round(BAR_WIDTH * displayedConditions / CONDITION_COUNT);
    }
}
