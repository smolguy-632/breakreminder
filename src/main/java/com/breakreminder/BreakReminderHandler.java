package com.breakreminder;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayerSP;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/**
 * Owns the screen-time clock, the cue sounds and the overlay paint.
 * <ul>
 *   <li>Accumulates play time on the client tick, but only while a world is loaded and no menu
 *       is open (pause screens should not burn your break timer).</li>
 *   <li>When the accumulated time reaches {@code intervalMinutes}, the overlay goes up for
 *       {@code durationSeconds} and the cue sounds are queued: door close, door open, boom.</li>
 *   <li>{@link #renderOverlay} is called from the {@code GuiIngame.renderGameOverlay} tail
 *       mixin, after the whole HUD has been drawn, so the dim + text sit on top of everything.</li>
 * </ul>
 */
public class BreakReminderHandler {

    private static final SoundEvent DOOR_CLOSE = SoundEvents.BLOCK_WOODEN_DOOR_CLOSE;
    private static final SoundEvent DOOR_OPEN = SoundEvents.BLOCK_WOODEN_DOOR_OPEN;
    private static final SoundEvent EXPLODE = SoundEvents.ENTITY_GENERIC_EXPLODE;

    private long playedMillis = 0L;
    private long lastTickMillis = 0L;
    private long overlayUntilMillis = 0L;
    private long cueStartMillis = 0L;
    private final List<Cue> cues = new ArrayList<Cue>();

    private static final class Cue {
        final long atMillis;
        final SoundEvent sound;
        final float volume;

        Cue(long atMillis, SoundEvent sound, float volume) {
            this.atMillis = atMillis;
            this.sound = sound;
            this.volume = volume;
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        long now = System.currentTimeMillis();
        long last = lastTickMillis == 0L ? now : lastTickMillis;
        lastTickMillis = now;
        long dt = now - last;
        if (dt < 0L) {
            dt = 0L;
        }
        if (dt > 2000L) {
            dt = 2000L; // lag spike / alt-tab: do not bank hours at once
        }

        if (!BreakReminderConfig.enabled) {
            playedMillis = 0L;
            cues.clear();
            overlayUntilMillis = 0L;
            return;
        }

        boolean inWorld = mc.world != null && mc.player != null && mc.currentScreen == null;
        if (inWorld) {
            playedMillis += dt;
        }

        // fire any queued sounds that are due
        if (!cues.isEmpty()) {
            long elapsed = now - cueStartMillis;
            Iterator<Cue> it = cues.iterator();
            while (it.hasNext()) {
                Cue cue = it.next();
                if (elapsed >= cue.atMillis) {
                    play(mc, cue);
                    it.remove();
                }
            }
        }

        if (inWorld && playedMillis >= BreakReminderConfig.intervalMinutes * 60_000L
                && now >= overlayUntilMillis) {
            playedMillis = 0L;
            overlayUntilMillis = now + BreakReminderConfig.durationSeconds * 1000L;
            if (BreakReminderConfig.playSounds && mc.player != null) {
                cueStartMillis = now;
                cues.clear();
                cues.add(new Cue(0L, DOOR_CLOSE, 1.0F));
                cues.add(new Cue(1200L, DOOR_OPEN, 1.0F));
                cues.add(new Cue(2400L, EXPLODE, 2.0F));
            }
        }
    }

    private void play(Minecraft mc, Cue cue) {
        EntityPlayerSP player = mc.player;
        if (player == null || mc.world == null) {
            return;
        }
        mc.world.playSound(player, player.posX, player.posY, player.posZ,
                cue.sound, SoundCategory.MASTER, cue.volume, 1.0F);
    }

    /** Painted by the mixin at the tail of {@code GuiIngame.renderGameOverlay}. */
    public void renderOverlay(Minecraft mc, ScaledResolution res) {
        long now = System.currentTimeMillis();
        if (now >= overlayUntilMillis) {
            return;
        }
        int width = res.getScaledWidth();
        int height = res.getScaledHeight();

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        // dim the whole screen
        GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.62F);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2d(0.0D, 0.0D);
        GL11.glVertex2d(width, 0.0D);
        GL11.glVertex2d(width, height);
        GL11.glVertex2d(0.0D, height);
        GL11.glEnd();

        // message, on top of the dim
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        net.minecraft.client.gui.FontRenderer font = mc.fontRenderer;
        if (font != null) {
            String line1 = "TAKE A BREAK";
            String line2 = "You have been looking at the screen for "
                    + BreakReminderConfig.intervalMinutes + " minutes";
            int x1 = (width - font.getStringWidth(line1)) / 2;
            int y1 = height / 2 - 22;
            int x2 = (width - font.getStringWidth(line2)) / 2;
            int y2 = height / 2 + 2;
            font.drawStringWithShadow(line1, x1, y1, 0xFFFFFF);
            font.drawStringWithShadow(line2, x2, y2, 0xFFD27A);
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glPopMatrix();
    }
}
