package com.quocnam.client.majestica;

import com.mojang.blaze3d.Blaze3D;
import com.quocnam.QuocnamsArtifacts;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;

import java.io.IOException;
import java.net.URI;

final class MajesticaScreen extends Screen {
    private final Runnable next;
    private Thread worker;
    private boolean closed;

    MajesticaScreen(Runnable next) {
        super(label("title"));
        this.next = next;
    }

    private static MutableComponent label(String key) {
        return Component.translatable("quocnamsartifacts.majestica." + key);
    }

    @Override
    protected void init() {
        var layout = LinearLayout.vertical().spacing(6);
        layout.defaultCellSetting().alignHorizontallyCenter();
        layout.addChild(new MultiLineTextWidget(title, font));
        layout.addChild(new MultiLineTextWidget(label("instructions").withStyle(ChatFormatting.BOLD), font).setMaxWidth(width - 100).setCentered(true));
        layout.addChild(new MultiLineTextWidget(Component.empty(), font));
        layout.addChild(new MultiLineTextWidget(label("notes").withColor(TextColor.YELLOW), font).setMaxWidth(width - 100).setCentered(true));
        layout.addChild(new MultiLineTextWidget(label("waiting"), font).setMaxWidth(width - 100).setCentered(true));
        layout.addChild(Button.builder(label("page").withColor(TextColor.GREEN), b -> Blaze3D.openUri(URI.create(
                "https://modrinth.com/resourcepack/blades-of-majestica"))).width(230).build());
        layout.addChild(Button.builder(label("folder"), b -> Blaze3D.openPath(minecraft.getResourcePackDirectory())).width(230).build());
        layout.addChild(Button.builder(label("skip"), b -> skip()).tooltip(Tooltip.create(label("notrecommended").withColor(TextColor.RED))).width(230).build());
        layout.arrangeElements();
        FrameLayout.centerInRectangle(layout, getRectangle());
        layout.visitWidgets(this::addRenderableWidget);
    }

    private void skip() {
        MajesticaPack.skipped = true;
        next.run();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void tick() {
        if (worker != null || closed) return;
        var directory = minecraft.getResourcePackDirectory();
        worker = Thread.startVirtualThread(() -> {
            try {
                var archive = MajesticaAssets.awaitArchive(directory);
                if (Thread.currentThread().isInterrupted()) return;
                MajesticaAssets.install(archive, MajesticaPack.cache());
                minecraft.execute(() -> {
                    if (closed) return;
                    minecraft.reloadResourcePacks().whenCompleteAsync((unused, failure) -> {
                        if (closed) return;
                        if (failure == null) next.run();
                        else failed(failure);
                    }, minecraft);
                });
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } catch (IOException | RuntimeException failure) {
                minecraft.execute(() -> {
                    if (!closed) failed(failure);
                });
            }
        });
    }

    @Override
    public void removed() {
        closed = true;
        if (worker != null) worker.interrupt();
        super.removed();
    }

    private void failed(Throwable cause) {
        QuocnamsArtifacts.LOGGER.warn("Could not install Blades of Majestica 2.0.1", cause);
        SystemToast.add(
                minecraft.gui.toastManager(), SystemToast.SystemToastId.PACK_LOAD_FAILURE,
                title, label("failure"));
        skip();
    }
}
