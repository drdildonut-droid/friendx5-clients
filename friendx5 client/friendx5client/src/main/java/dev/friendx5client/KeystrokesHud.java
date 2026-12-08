package dev.friendx5client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayDeque;
import java.util.Deque;

/** All version-sensitive GUI drawing lives in this one file. */
public final class KeystrokesHud {
    private static final int SIZE = 22;
    private static final int GAP = 2;
    private static final int OFF = 0x80000000;
    private static final int ON = 0xCC9B5CFF;

    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static final Deque<Long> rightClicks = new ArrayDeque<>();
    private static boolean prevLeft, prevRight;

    public static void tick(Minecraft mc) {
        boolean l = mc.options.keyAttack.isDown();
        boolean r = mc.options.keyUse.isDown();
        long now = System.currentTimeMillis();
        if (l && !prevLeft) leftClicks.add(now);
        if (r && !prevRight) rightClicks.add(now);
        prevLeft = l;
        prevRight = r;
        while (!leftClicks.isEmpty() && now - leftClicks.peek() > 1000) leftClicks.poll();
        while (!rightClicks.isEmpty() && now - rightClicks.peek() > 1000) rightClicks.poll();
    }

    public static void render(GuiGraphics g) {
        if (!Friendx5Config.keystrokes) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        Font font = mc.font;

        int x0 = 8;
        int y0 = mc.getWindow().getGuiScaledHeight() / 2 - 40;
        int step = SIZE + GAP;

        box(g, font, x0 + step, y0, SIZE, SIZE, "W", mc.options.keyUp.isDown());
        box(g, font, x0, y0 + step, SIZE, SIZE, "A", mc.options.keyLeft.isDown());
        box(g, font, x0 + step, y0 + step, SIZE, SIZE, "S", mc.options.keyDown.isDown());
        box(g, font, x0 + 2 * step, y0 + step, SIZE, SIZE, "D", mc.options.keyRight.isDown());

        int w3 = SIZE * 3 + GAP * 2;
        box(g, font, x0, y0 + 2 * step, w3, 10, "SPACE", mc.options.keyJump.isDown());

        int hw = (w3 - GAP) / 2;
        box(g, font, x0, y0 + 2 * step + 12, hw, SIZE, "LMB " + leftClicks.size(), mc.options.keyAttack.isDown());
        box(g, font, x0 + hw + GAP, y0 + 2 * step + 12, hw, SIZE, "RMB " + rightClicks.size(), mc.options.keyUse.isDown());
    }

    private static void box(GuiGraphics g, Font font, int x, int y, int w, int h, String label, boolean down) {
        g.fill(x, y, x + w, y + h, down ? ON : OFF);
        int tx = x + (w - font.width(label)) / 2;
        int ty = y + (h - font.lineHeight) / 2 + 1;
        g.drawString(font, label, tx, ty, 0xFFFFFFFF);
    }

    private KeystrokesHud() {}
}
