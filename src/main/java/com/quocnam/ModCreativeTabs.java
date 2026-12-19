package com.quocnam;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, QuocnamsArtifacts.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> QUOCNAMS_ARTIFACTS =
            CREATIVE_MODE_TABS.register("quocnams_artifacts", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.quocnamsartifacts"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> ModItems.SOUL_DEVOURER.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.SABRE.get());
                        output.accept(ModItems.AQUATIC_SACRED_BLADE.get());
                        output.accept(ModItems.SOUL_DEVOURER.get());
                        output.accept(ModItems.YORU.get());
                        output.accept(ModItems.KATANA.get());
                        output.accept(ModItems.WAKIZASHI.get());
                        output.accept(ModItems.WAKIZASHIB.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
