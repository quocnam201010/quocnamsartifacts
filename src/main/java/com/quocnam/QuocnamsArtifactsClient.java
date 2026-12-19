package com.quocnam;

import com.quocnam.client.gui.WeaponHud;
import com.quocnam.items.weapons.AquaticSacredBladeItem;
import com.quocnam.items.weapons.SabreItem;
import com.quocnam.items.weapons.SoulDevourerItem;
import com.quocnam.items.weapons.YoruItem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.util.List;
import java.util.Map;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = QuocnamsArtifacts.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = QuocnamsArtifacts.MODID, value = Dist.CLIENT)
public class QuocnamsArtifactsClient {
    public QuocnamsArtifactsClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void registerHudLayers(RegisterGuiLayersEvent event) {
        var weaponHud = new WeaponHud(Map.of(
                ModItems.SABRE.getId(),
                List.of(new WeaponHud.ConditionDisplay(SabreItem.MAX_CONDITIONS, SabreItem::countConditions)),
                ModItems.AQUATIC_SACRED_BLADE.getId(),
                List.of(
                        new WeaponHud.ConditionDisplay(AquaticSacredBladeItem.MAX_CONDITIONS, AquaticSacredBladeItem::countConditions),
                        new WeaponHud.ConditionDisplay(AquaticSacredBladeItem.MAX_CHARGES, AquaticSacredBladeItem::countCharges)
                ),
                ModItems.SOUL_DEVOURER.getId(),
                List.of(new WeaponHud.ConditionDisplay(SoulDevourerItem.MAX_STACKS, SoulDevourerItem::countStacks)),
                ModItems.YORU.getId(),
                List.of(new WeaponHud.ConditionDisplay(YoruItem.MAX_CONDITIONS, YoruItem::countConditions))
        ));
        event.registerAboveAll(Identifier.fromNamespaceAndPath(QuocnamsArtifacts.MODID, "sabre_hud"), weaponHud::render);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        QuocnamsArtifacts.LOGGER.info("HELLO FROM CLIENT SETUP");
        QuocnamsArtifacts.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }
}
