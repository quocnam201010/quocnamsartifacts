package com.quocnam;

import com.quocnam.client.gui.WeaponHud;
import com.quocnam.items.weapons.AquaticSacredBladeConditions;
import com.quocnam.items.weapons.SabreConditions;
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

import java.util.Map;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = QuocnamsSandbox.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = QuocnamsSandbox.MODID, value = Dist.CLIENT)
public class QuocnamsSandboxClient {
    public QuocnamsSandboxClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void registerHudLayers(RegisterGuiLayersEvent event) {
        var weaponHud = new WeaponHud(Map.of(
                ModItems.SABRE.getId(),
                new WeaponHud.ConditionDisplay(2, holder -> SabreConditions.evaluate(holder).count()),
                ModItems.AQUATIC_SACRED_BLADE.getId(),
                new WeaponHud.ConditionDisplay(2, holder -> AquaticSacredBladeConditions.evaluate(holder).count())
        ));
        event.registerAboveAll(Identifier.fromNamespaceAndPath(QuocnamsSandbox.MODID, "sabre_hud"), weaponHud::render);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        QuocnamsSandbox.LOGGER.info("HELLO FROM CLIENT SETUP");
        QuocnamsSandbox.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }
}
