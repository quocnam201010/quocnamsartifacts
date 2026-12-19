package com.quocnam.mixin;

import com.quocnam.client.majestica.MajesticaPack;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Function;

@Mixin(Gui.class)
abstract class StartupScreensMixin {
    @Inject(method = "addInitialScreens", at = @At("HEAD"))
    private void quocnamsartifacts$addInstaller(List<Function<Runnable, Screen>> screens, CallbackInfoReturnable<Boolean> result) {
        MajesticaPack.addInstaller(screens);
    }
}
