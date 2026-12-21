package com.breakreminder.client;

import com.breakreminder.Tags;
import net.minecraftforge.fml.client.DefaultGuiFactory;

/** Gives the mod a "Config" button in the Mods menu, generated from {@link com.breakreminder.BreakReminderConfig}. */
public class BreakReminderGuiFactory extends DefaultGuiFactory {

    public BreakReminderGuiFactory() {
        super(Tags.MODID, Tags.MODNAME);
    }
}
