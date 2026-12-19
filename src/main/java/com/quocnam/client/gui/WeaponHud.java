package com.quocnam.client.gui;

import com.quocnam.QuocnamsArtifacts;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

public final class WeaponHud {
    public static final Identifier DEFAULT_BAR_BACKGROUND =
            Identifier.fromNamespaceAndPath(QuocnamsArtifacts.MODID, "green_background_short");
    public static final Identifier DEFAULT_BAR_PROGRESS =
            Identifier.fromNamespaceAndPath(QuocnamsArtifacts.MODID, "green_progress_short");

    public record ConditionDisplay(
            int maxConditions,
            ToIntFunction<LivingEntity> countConditions,
            Identifier backgroundSprite,
            Identifier progressSprite
    ) {
        public ConditionDisplay(int maxConditions, ToIntFunction<LivingEntity> countConditions) {
            this(maxConditions, countConditions, DEFAULT_BAR_BACKGROUND, DEFAULT_BAR_PROGRESS);
        }
    }

    private static final int LEFT_MARGIN = 8;
    private static final int ITEM_SIZE = 16;
    private static final int INDICATOR_GAP = 4;
    private static final int BAR_WIDTH = 50;
    private static final int BAR_HEIGHT = 5;
    private static final int BAR_GAP = 2;
    private static final int TICKS_PER_CONDITION = 10;

    private final Map<Identifier, List<ConditionDisplay>> displays;
    private Identifier activeWeapon;
    private List<BarAnimation> barAnimations = List.of();

    public WeaponHud(Map<Identifier, List<ConditionDisplay>> displays) {
        Map<Identifier, List<ConditionDisplay>> copied = new HashMap<>(displays.size());
        for (var entry : displays.entrySet()) {
            copied.put(entry.getKey(), List.copyOf(entry.getValue()));
        }
        this.displays = Map.copyOf(copied);
    }

    public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || minecraft.gui.screen() != null || minecraft.gui.hud.isHidden()) {
            activeWeapon = null;
            barAnimations = List.of();
            return;
        }

        var heldStack = player.getMainHandItem();
        var weapon = BuiltInRegistries.ITEM.getKey(heldStack.getItem());
        var weaponDisplays = displays.get(weapon);
        if (weaponDisplays == null || weaponDisplays.isEmpty()) {
            activeWeapon = null;
            barAnimations = List.of();
            return;
        }
        if (!weapon.equals(activeWeapon)) {
            activeWeapon = weapon;
            barAnimations = new ArrayList<>(weaponDisplays.size());
            for (int i = 0; i < weaponDisplays.size(); i++) {
                barAnimations.add(new BarAnimation());
            }
        }

        int centerY = graphics.guiHeight() / 2;
        graphics.item(player, heldStack, LEFT_MARGIN, centerY - ITEM_SIZE / 2, 0);

        int barCount = weaponDisplays.size();
        int totalHeight = barCount * BAR_HEIGHT + (barCount - 1) * BAR_GAP;
        int startY = centerY - totalHeight / 2;
        int barX = LEFT_MARGIN + ITEM_SIZE + INDICATOR_GAP;
        double currentTick = minecraft.gui.hud.getGuiTicks() + (double) deltaTracker.getGameTimeDeltaPartialTick(true);

        for (int i = 0; i < barCount; i++) {
            ConditionDisplay display = weaponDisplays.get(i);
            BarAnimation animation = barAnimations.get(i);
            int barY = startY + i * (BAR_HEIGHT + BAR_GAP);
            int conditionsMet = display.countConditions().applyAsInt(player);

            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, display.backgroundSprite(), barX, barY, BAR_WIDTH, BAR_HEIGHT);

            int fillWidth = (int) Math.round(BAR_WIDTH
                    * animation.animatedConditions(conditionsMet, display.maxConditions(), currentTick)
                    / display.maxConditions());
            if (fillWidth > 0) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, display.progressSprite(),
                        BAR_WIDTH, BAR_HEIGHT, 0, 0, barX, barY, fillWidth, BAR_HEIGHT);
            }
        }
    }

    private static final class BarAnimation {
        private static final double MAX_FULL_BAR_TRANSITION_TICKS = 20.0;
        private int targetConditions = -1;
        private double startingConditions;
        private double transitionStartTick;

        private double animatedConditions(int conditionsMet, int maxConditions, double currentTick) {
            if (targetConditions < 0) {
                startingConditions = conditionsMet;
                targetConditions = conditionsMet;
                transitionStartTick = currentTick;
            }

            double distance = targetConditions - startingConditions;
            double stepPerTick = Math.max(1.0 / TICKS_PER_CONDITION, maxConditions / MAX_FULL_BAR_TRANSITION_TICKS);
            double elapsedConditions = (currentTick - transitionStartTick) * stepPerTick;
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
}
