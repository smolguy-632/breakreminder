package com.breakreminder;

import net.minecraftforge.common.config.Config;

/**
 * Stored in {@code config/breakreminder.cfg} and editable in-game from the Mods menu.
 * Forge fills the static fields automatically and {@link BreakReminder} re-syncs them when the
 * config screen is saved, so changes apply immediately without a restart.
 */
@Config(modid = Tags.MODID, name = Tags.MODID)
public class BreakReminderConfig {

    @Config.Name("enabled")
    @Config.Comment("Master switch. When false the timer never runs and no overlay appears.")
    public static boolean enabled = true;

    @Config.Name("intervalMinutes")
    @Config.Comment({
            "How many minutes of play time between break reminders.",
            "Counts only while you are actually in a world with no menu open;",
            "time spent in the pause/inventory screens does not count."
    })
    @Config.RangeInt(min = 1, max = 240)
    public static int intervalMinutes = 20;

    @Config.Name("durationSeconds")
    @Config.Comment("How many seconds the full-screen 'take a break' overlay stays up.")
    @Config.RangeInt(min = 1, max = 60)
    public static int durationSeconds = 5;

    @Config.Name("playSounds")
    @Config.Comment({
            "Play the notification sounds with the overlay: wooden door closing, wooden door",
            "opening, then a creeper-style explosion, so the break is impossible to miss."
    })
    public static boolean playSounds = true;
}
