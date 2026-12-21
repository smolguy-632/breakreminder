package com.breakreminder.mixin;

import com.breakreminder.BreakReminder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Paints the break overlay at the very end of the HUD pass, so the dim and the message sit on
 * top of the hotbar, crosshair, chat and everything else the HUD draws.
 */
@Mixin(GuiIngame.class)
public abstract class GuiIngameOverlayMixin {

    @Inject(method = "renderGameOverlay", at = @At("TAIL"))
    private void breakreminder$overlay(float partialTicks, CallbackInfo ci) {
        if (BreakReminder.HANDLER != null) {
            BreakReminder.HANDLER.renderOverlay(Minecraft.getMinecraft(),
                    new ScaledResolution(Minecraft.getMinecraft()));
        }
    }
}
