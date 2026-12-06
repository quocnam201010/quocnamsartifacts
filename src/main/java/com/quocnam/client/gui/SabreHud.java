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
    private static final Identifier BAR_BACKGROUND =
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "green_background_short");
    private static final Identifier BAR_PROGRESS =
            Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "green_progress_short");

    private SabreHud() {
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || minecraft.gui.screen() != null || minecraft.gui.hud.isHidden()
                || !SabreConditions.isHoldingSabre(player)) {
            return;
        }

        int centerY = graphics.guiHeight() / 2;
        graphics.item(player, player.getMainHandItem(), LEFT_MARGIN, centerY - ITEM_SIZE / 2, 0);
        int conditionsMet = SabreConditions.evaluate(player).count();
        int barX = LEFT_MARGIN + ITEM_SIZE + INDICATOR_GAP;
        int barY = centerY - BAR_HEIGHT / 2;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BAR_BACKGROUND, barX, barY, BAR_WIDTH, BAR_HEIGHT);

        int fillWidth = BAR_WIDTH * conditionsMet / CONDITION_COUNT;
        if (fillWidth > 0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BAR_PROGRESS,
                    BAR_WIDTH, BAR_HEIGHT, 0, 0, barX, barY, fillWidth, BAR_HEIGHT);
        }

        // Alternative numeric indicator
        // graphics.text(minecraft.font, conditionsMet + "/" + CONDITION_COUNT,
        //         barX, centerY - minecraft.font.lineHeight / 2, 0xFFFFFFFF, true);
    }
}
