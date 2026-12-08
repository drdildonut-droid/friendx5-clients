package dev.friendx5client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.Random;

/**
 * Retro synthwave title screen. Everything is drawn with plain fills and text
 * so it has no texture dependencies.
 */
public class RetroTitleScreen extends Screen {
    private static final String[] LABELS = {"SINGLEPLAYER", "MULTIPLAYER", "OPTIONS", "QUIT GAME"};
    private static final int BTN_W = 200, BTN_H = 22, BTN_GAP = 7;

    private final float[] starX = new float[80], starY = new float[80], starPhase = new float[80];
    private int mouseXs, mouseYs;
    private int btnX, btnY0;

    public RetroTitleScreen() {
        super(Component.literal("FriendX5 Client"));
        Random r = new Random(5);
        for (int i = 0; i < starX.length; i++) {
            starX[i] = r.nextFloat();
            starY[i] = r.nextFloat() * 0.6f;
            starPhase[i] = r.nextFloat() * 6.28f;
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    // ---------------------------------------------------------------- render

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        mouseXs = mouseX;
        mouseYs = mouseY;
        long now = System.currentTimeMillis();
        double time = now / 1000.0;
        int w = this.width, h = this.height;
        int horizon = (int) (h * 0.58f);

        drawSky(g, w, horizon);
        drawStars(g, w, time);
        drawSun(g, w, horizon);
        drawGround(g, w, h, horizon, time);
        drawTitle(g, w, h, time);
        drawButtons(g, w, h);
        drawFooter(g, w, h, time);
        drawScanlines(g, w, h);
    }

    private void drawSky(GuiGraphics g, int w, int horizon) {
        for (int y = 0; y < horizon; y += 2) {
            float t = y / (float) horizon;
            int c;
            if (t < 0.6f) c = lerp(0x0B0221, 0x3A0C78, t / 0.6f);
            else c = lerp(0x3A0C78, 0xFF3C8C, (t - 0.6f) / 0.4f);
            g.fill(0, y, w, Math.min(y + 2, horizon), 0xFF000000 | c);
        }
    }

    private void drawStars(GuiGraphics g, int w, double time) {
        int horizon = (int) (this.height * 0.58f);
        for (int i = 0; i < starX.length; i++) {
            int x = (int) (starX[i] * w);
            int y = (int) (starY[i] * horizon);
            float tw = 0.5f + 0.5f * (float) Math.sin(time * 2.0 + starPhase[i]);
            int a = 80 + (int) (175 * tw);
            g.fill(x, y, x + 1 + (i % 7 == 0 ? 1 : 0), y + 1 + (i % 7 == 0 ? 1 : 0), (a << 24) | 0xFFFFFF);
        }
    }

    private void drawSun(GuiGraphics g, int w, int horizon) {
        int r = (int) (this.height * 0.2f);
        int cx = w / 2;
        int cy = horizon - (int) (r * 0.35f);
        for (int y = cy - r; y < horizon; y++) {
            float u = (y - (cy - r)) / (2f * r);
            if (u > 0.45f && (y % 8) < (u - 0.45f) * 16f) continue; // retro stripes
            float dy = y - cy;
            int half = (int) Math.sqrt(Math.max(0, (double) r * r - dy * dy));
            int c = lerp(0xFFE45A, 0xFF2E93, Math.min(1f, u));
            g.fill(cx - half, y, cx + half, y + 1, 0xFF000000 | c);
        }
    }

    private void drawGround(GuiGraphics g, int w, int h, int horizon, double time) {
        for (int y = horizon; y < h; y += 2) {
            float t = (y - horizon) / (float) (h - horizon);
            g.fill(0, y, w, Math.min(y + 2, h), 0xFF000000 | lerp(0x1A0536, 0x07010F, t));
        }
        // glowing horizon line
        g.fill(0, horizon, w, horizon + 1, 0xFFFF5EC8);
        g.fill(0, horizon + 1, w, horizon + 3, 0x66FF5EC8);

        // scrolling horizontal lines (perspective)
        int n = 14;
        double scroll = (time * 0.35) % 1.0;
        for (int i = 0; i < n; i++) {
            double z = ((i + scroll) / n);
            int y = horizon + (int) ((h - horizon) * z * z);
            int a = 40 + (int) (200 * z);
            g.fill(0, y, w, y + 1 + (z > 0.6 ? 1 : 0), (a << 24) | 0x3CE6FF);
        }
        // converging vertical lines
        int cx = w / 2;
        for (int y = horizon + 2; y < h; y += 2) {
            float t = (y - horizon) / (float) (h - horizon);
            int a = 60 + (int) (150 * t);
            for (int k = -24; k <= 24; k++) {
                int x = cx + (int) (k * w * 0.1f * t);
                g.fill(x, y, x + 1, y + 2, (a << 24) | 0xFF3CC8);
            }
        }
    }

    private void drawTitle(GuiGraphics g, int w, int h, double time) {
        Font font = this.font;
        String title = "FRIENDX5";
        float s = Math.min(6f, (w * 0.75f) / font.width(title));
        float bob = (float) Math.sin(time * 1.6) * 2f;
        float ty = h * 0.07f + bob;
        float tx = (w - font.width(title) * s) / 2f;

        scaledText(g, font, title, tx - 1.5f, ty, s, 0xFF00F0FF);  // cyan ghost
        scaledText(g, font, title, tx + 1.5f, ty, s, 0xFFFF2E93);  // pink ghost
        scaledText(g, font, title, tx, ty, s, 0xFFFFFFFF);

        String sub = "C  L  I  E  N  T";
        float s2 = Math.max(1.5f, s * 0.38f);
        float sx = (w - font.width(sub) * s2) / 2f;
        float sy = ty + font.lineHeight * s + 4f;
        scaledText(g, font, sub, sx, sy, s2, 0xFFFFE45A);
    }

    private void drawButtons(GuiGraphics g, int w, int h) {
        btnX = (w - BTN_W) / 2;
        int total = LABELS.length * BTN_H + (LABELS.length - 1) * BTN_GAP;
        btnY0 = (int) (h * 0.40f);
        if (btnY0 + total > h - 20) btnY0 = h - 20 - total;

        for (int i = 0; i < LABELS.length; i++) {
            int y = btnY0 + i * (BTN_H + BTN_GAP);
            boolean hover = inside(mouseXs, mouseYs, btnX, y, BTN_W, BTN_H);
            int border = hover ? 0xFFFF2E93 : 0xFF00F0FF;
            int fill = hover ? 0xE02A0A4A : 0xD0080214;

            g.fill(btnX - 1, y - 1, btnX + BTN_W + 1, y + BTN_H + 1, border);
            g.fill(btnX, y, btnX + BTN_W, y + BTN_H, fill);
            // pixel corner notches
            g.fill(btnX - 1, y - 1, btnX + 2, y + 2, 0xFFFFFFFF & border);

            String text = (hover ? "> " : "  ") + LABELS[i] + (hover ? " <" : "  ");
            int tx = btnX + (BTN_W - this.font.width(text)) / 2;
            int ty = y + (BTN_H - this.font.lineHeight) / 2 + 1;
            g.drawString(this.font, text, tx + 1, ty + 1, 0xFF000000);
            g.drawString(this.font, text, tx, ty, hover ? 0xFFFFE45A : 0xFFFFFFFF);
        }
    }

    private void drawFooter(GuiGraphics g, int w, int h, double time) {
        g.drawString(this.font, "FRIENDX5 CLIENT v1.0  |  MC 1.21.11", 6, h - 12, 0xFF9AA0FF);
        if (((int) (time * 2)) % 2 == 0) {
            String s = "- PRESS START -";
            g.drawString(this.font, s, (w - this.font.width(s)) / 2, h - 12, 0xFFFF5EC8);
        }
    }

    private void drawScanlines(GuiGraphics g, int w, int h) {
        for (int y = 0; y < h; y += 3) g.fill(0, y, w, y + 1, 0x22000000);
    }

    // --------------------------------------------------------------- helpers

    private static void scaledText(GuiGraphics g, Font font, String text, float x, float y, float s, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(s, s);
        g.drawString(font, text, 0, 0, color);
        g.pose().popMatrix();
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static int lerp(int a, int b, float f) {
        f = Math.max(0f, Math.min(1f, f));
        int r = (int) (((a >> 16) & 255) * (1 - f) + ((b >> 16) & 255) * f);
        int gr = (int) (((a >> 8) & 255) * (1 - f) + ((b >> 8) & 255) * f);
        int bl = (int) ((a & 255) * (1 - f) + (b & 255) * f);
        return (r << 16) | (gr << 8) | bl;
    }

    // ----------------------------------------------------------------- input

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (int i = 0; i < LABELS.length; i++) {
                int y = btnY0 + i * (BTN_H + BTN_GAP);
                if (inside((int) event.x(), (int) event.y(), btnX, y, BTN_W, BTN_H)) {
                    Minecraft mc = Minecraft.getInstance();
                    mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    activate(mc, i);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void activate(Minecraft mc, int index) {
        switch (index) {
            case 0 -> mc.setScreen(new SelectWorldScreen(this));
            case 1 -> mc.setScreen(new JoinMultiplayerScreen(this));
            case 2 -> mc.setScreen(new OptionsScreen(this, mc.options));
            default -> mc.stop();
        }
    }
}
