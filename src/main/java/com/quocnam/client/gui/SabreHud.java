package com.quocnam.client.gui;

import com.quocnam.items.weapons.SabreConditions;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class SabreHud {
    private static final int LEFT_MARGIN = 8;
    private static final int ITEM_SIZE = 16;
    private static final int TEXT_GAP = 4;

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
        graphics.text(minecraft.font, SabreConditions.evaluate(player).count() + "/2",
                LEFT_MARGIN + ITEM_SIZE + TEXT_GAP, centerY - minecraft.font.lineHeight / 2, 0xFFFFFFFF, true);
    }
}
