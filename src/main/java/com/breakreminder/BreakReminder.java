package com.breakreminder;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Break Reminder — a screen-time nudger: every {@code intervalMinutes} of play it slams a
 * full-screen "take a break" overlay for a few seconds, with door close/open and an explosion
 * cue so you actually notice it. The clock/sound logic lives in {@link BreakReminderHandler};
 * the overlay is painted by {@link com.breakreminder.mixin.GuiIngameOverlayMixin}.
 */
@Mod(modid = Tags.MODID,
        name = Tags.MODNAME,
        version = Tags.VERSION,
        acceptedMinecraftVersions = "[1.12.2]",
        clientSideOnly = true,
        guiFactory = "com.breakreminder.client.BreakReminderGuiFactory",
        dependencies = "required-after:mixinbooter@[8.0,);")
public class BreakReminder {

    public static final Logger LOGGER = LogManager.getLogger(Tags.MODID);

    public static BreakReminderHandler HANDLER;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        HANDLER = new BreakReminderHandler();
        MinecraftForge.EVENT_BUS.register(HANDLER);
        LOGGER.info("Break Reminder loaded (enabled: {}, every {} min, {}s overlay, sounds: {}).",
                BreakReminderConfig.enabled, BreakReminderConfig.intervalMinutes,
                BreakReminderConfig.durationSeconds, BreakReminderConfig.playSounds);
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (Tags.MODID.equals(event.getModID())) {
            ConfigManager.sync(Tags.MODID, Config.Type.INSTANCE);
        }
    }
}
