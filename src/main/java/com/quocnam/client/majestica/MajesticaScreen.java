package com.quocnam.client.majestica;

import com.mojang.blaze3d.Blaze3D;
import com.quocnam.QuocnamsSandbox;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.net.URI;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

final class MajesticaScreen extends Screen {
    private final Runnable next;
    private CompletableFuture<Boolean> check;
    private int waitTicks;
    private boolean reloading;

    MajesticaScreen(Runnable next) {
        super(label("title"));
        this.next = next;
    }

    private static Component label(String key) {
        return Component.translatable("quocnamssandbox.majestica." + key);
    }

    @Override
    protected void init() {
        var layout = LinearLayout.vertical().spacing(6);
        layout.defaultCellSetting().alignHorizontallyCenter();
        layout.addChild(new MultiLineTextWidget(title, font));
        layout.addChild(new MultiLineTextWidget(label("instructions"), font).setMaxWidth(width - 28).setCentered(true));
        layout.addChild(Button.builder(label("page"), b -> Blaze3D.openUri(URI.create(
                "https://modrinth.com/resourcepack/blades-of-majestica"))).width(230).build());
        layout.addChild(Button.builder(label("folder"), b -> Blaze3D.openPath(minecraft.getResourcePackDirectory())).width(230).build());
        layout.addChild(Button.builder(label("skip"), b -> skip()).width(230).build());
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
        if (reloading) return;
        try {
            if (check != null && check.isDone()) {
                boolean installed = check.join();
                check = null;
                if (installed) {
                    reloading = true;
                    minecraft.reloadResourcePacks().whenCompleteAsync((unused, failure) -> {
                        if (failure == null) next.run();
                        else failed(failure);
                    }, minecraft);
                    return;
                }
                waitTicks = 20;
            }
            if (check == null && waitTicks-- <= 0) {
                var directory = minecraft.getResourcePackDirectory();
                check = CompletableFuture.supplyAsync(() -> {
                    try {
                        var archive = MajesticaAssets.findArchive(directory);
                        if (archive == null) return false;
                        MajesticaAssets.install(archive, MajesticaPack.cache());
                        return true;
                    } catch (IOException e) {
                        throw new CompletionException(e);
                    }
                });
            }
        } catch (CompletionException e) {
            failed(e);
        }
    }

    private void failed(Throwable cause) {
        QuocnamsSandbox.LOGGER.warn("Could not install Blades of Majestica 2.0.1", cause);
        SystemToast.add(
                minecraft.gui.toastManager(), SystemToast.SystemToastId.PACK_LOAD_FAILURE,
                title, label("failure"));
        skip();
    }
}
