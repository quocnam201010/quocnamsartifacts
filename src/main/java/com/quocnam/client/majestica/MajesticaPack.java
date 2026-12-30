package com.quocnam.client.majestica;

import com.quocnam.QuocnamsArtifacts;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.resource.JarContentsPackResources;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@EventBusSubscriber(modid = QuocnamsArtifacts.MODID, value = Dist.CLIENT)
public final class MajesticaPack {
    static boolean skipped;

    static Path cache() {
        return FMLPaths.GAMEDIR.get().resolve("quocnamsartifacts/majestica-2.0.1.zip");
    }

    public static void addInstaller(List<Function<Runnable, Screen>> screens) {
        if (!MajesticaAssets.validCache(cache())) screens.add(MajesticaScreen::new);
    }

    @SubscribeEvent
    static void register(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
        event.addRepositorySource(accept -> {
            Pack.ResourcesSupplier resources;
            Path cachePath = cache();
            if (!skipped && MajesticaAssets.validCache(cachePath)) {
                try {
                    QuocnamsArtifacts.LOGGER.info("Loading cached Majestica pack {}", cachePath);
                    QuocnamsArtifacts.LOGGER.info("SHA-512 = {}", MajesticaAssets.hash(cachePath));
                } catch (IOException e) {
                    QuocnamsArtifacts.LOGGER.warn("Could not compute SHA-512 for cached Majestica pack {}", cachePath, e);
                }
                resources = new FilePackResources.FileResourcesSupplier(cachePath);
            } else {
                var jar = ModList.get().getModFileById(QuocnamsArtifacts.MODID).getFile().getContents();
                resources = new JarContentsPackResources.JarContentsResourcesSupplier(jar, "majestica_fallback");
            }
            var location = new PackLocationInfo("quocnamsartifacts/weapon_visuals", Component.literal("Weapon visuals"), PackSource.BUILT_IN, Optional.empty());
            var selection = new PackSelectionConfig(true, Pack.Position.BOTTOM, false);
            var pack = Pack.readMetaAndCreate(location, resources, PackType.CLIENT_RESOURCES, selection);
            if (pack != null) accept.accept(pack.hidden());
        });
    }
}
