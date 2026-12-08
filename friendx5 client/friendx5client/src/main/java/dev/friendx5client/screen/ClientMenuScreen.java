package dev.friendx5client.screen;

import dev.friendx5client.Friendx5Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ClientMenuScreen extends Screen {
    private final Screen parent;
    public ClientMenuScreen(Screen parent) { super(Component.literal("FriendX5")); this.parent = parent; }

    @Override protected void init() {
        int w = 190, x = (this.width - w) / 2, y = this.height / 4;
        addRenderableWidget(Button.builder(Component.literal("FOV -"), b -> { Friendx5Config.fov = Math.max(Friendx5Config.MIN_FOV, Friendx5Config.fov - 5); Friendx5Config.save(); }).bounds(x, y, 60, 20).build());
        addRenderableWidget(Button.builder(Component.literal("FOV: " + Friendx5Config.fov), b -> { Friendx5Config.fov = Math.min(Friendx5Config.MAX_FOV, Friendx5Config.fov + 5); Friendx5Config.save(); b.setMessage(Component.literal("FOV: " + Friendx5Config.fov)); }).bounds(x + 65, y, 60, 20).build());
        addRenderableWidget(Button.builder(Component.literal("FOV +"), b -> { Friendx5Config.fov = Math.min(Friendx5Config.MAX_FOV, Friendx5Config.fov + 5); Friendx5Config.save(); }).bounds(x + 130, y, 60, 20).build());
        addToggle(x, y + 28, "Zoom: hold C", true, null);
        addToggle(x, y + 52, "Redstone Debug", Friendx5Config.blockEntityDebug, v -> Friendx5Config.blockEntityDebug = v);
        addToggle(x, y + 76, "Block Entity Debug (128)", Friendx5Config.storageBlockDebug, v -> Friendx5Config.storageBlockDebug = v);
        addToggle(x, y + 100, "Spawner Debug", Friendx5Config.spawnerDebug, v -> Friendx5Config.spawnerDebug = v);
        addToggle(x, y + 124, "Username Hider (HUD only)", Friendx5Config.usernameHider, v -> Friendx5Config.usernameHider = v);
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose()).bounds(x, y + 154, w, 20).build());
    }

    private void addToggle(int x, int y, String label, boolean value, java.util.function.Consumer<Boolean> setter) {
        if (setter == null) { addRenderableWidget(Button.builder(Component.literal(label), b -> {}).bounds(x, y, 190, 20).build()); return; }
        addRenderableWidget(Button.builder(Component.literal(label + ": " + (value ? "ON" : "OFF")), b -> {
            boolean next = !labelValue(label); setter.accept(next); Friendx5Config.save(); b.setMessage(Component.literal(label + ": " + (next ? "ON" : "OFF")));
        }).bounds(x, y, 190, 20).build());
    }
    private boolean labelValue(String label) {
        return switch (label) { case "Redstone Debug" -> Friendx5Config.blockEntityDebug; case "Block Entity Debug (128)" -> Friendx5Config.storageBlockDebug; case "Spawner Debug" -> Friendx5Config.spawnerDebug; case "Username Hider (HUD only)" -> Friendx5Config.usernameHider; default -> false; };
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta); graphics.drawCenteredString(font, title, width / 2, height / 4 - 24, 0xFFFFFF); super.render(graphics, mouseX, mouseY, delta);
    }
    @Override public void onClose() { if (minecraft != null) minecraft.setScreen(parent); }
}
