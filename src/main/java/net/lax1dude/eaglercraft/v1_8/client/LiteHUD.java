package net.lax1dude.eaglercraft.v1_8.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.lax1dude.eaglercraft.v1_8.Mouse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;

public class LiteHUD {
    public static boolean toggleSprint = true;
    public static boolean showHUD = true;

    private static final List<Long> leftClicks = new ArrayList<>();
    private static boolean wasMouseDown = false;

    private static int lastFps = -1;
    private static int lastCps = -1;
    private static String cachedStats = "FPS: 0 | CPS: 0";

    public static void onClientTick(Minecraft mc) {
        if (mc.thePlayer == null || mc.theWorld == null) return;

        // Zero-overhead Toggle Sprint
        if (toggleSprint && !mc.thePlayer.isSneaking() && mc.thePlayer.moveForward > 0.0F) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
        }
    }

    public static void recordClick() {
        boolean isMouseDown = Mouse.isButtonDown(0);
        if (isMouseDown && !wasMouseDown) {
            leftClicks.add(System.currentTimeMillis());
        }
        wasMouseDown = isMouseDown;
    }

    private static int getCps() {
        long now = System.currentTimeMillis();
        Iterator<Long> it = leftClicks.iterator();
        while (it.hasNext()) {
            if (now - it.next() > 1000L) {
                it.remove();
            }
        }
        return leftClicks.size();
    }

    public static void render(Minecraft mc) {
        if (!showHUD || mc.gameSettings.showDebugInfo) return;

        int fps = Minecraft.getDebugFPS();
        int cps = getCps();

        // Only allocate a new String when FPS or CPS changes
        if (fps != lastFps || cps != lastCps) {
            lastFps = fps;
            lastCps = cps;
            cachedStats = "FPS: " + fps + " | CPS: " + cps;
        }

        FontRenderer fr = mc.fontRendererObj;
        int width = fr.getStringWidth(cachedStats);
        Gui.drawRect(4, 4, 8 + width, 16, 0x90000000);
        fr.drawStringWithShadow(cachedStats, 6, 6, 0xFFFFFFFF);
    }
}
