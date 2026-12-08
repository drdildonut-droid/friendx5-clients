package dev.friendx5client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import dev.friendx5client.screen.ClientMenuScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Friendx5Client implements ClientModInitializer {
    public static final String ID = "friendx5client";
    public static final float ZOOM_FACTOR = 4.0f;

    /** 0 = no zoom, 1 = fully zoomed. Smoothed every tick. */
    public static float zoomProgress = 0f;

    private static KeyMapping zoomKey, fovUpKey, fovDownKey, galaxyKey, keystrokesKey, blockDebugKey, spawnerDebugKey, menuKey;

    @Override
    public void onInitializeClient() {
        Friendx5Config.load();

        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        zoomKey = key("zoom", GLFW.GLFW_KEY_C, cat);
        fovUpKey = key("fov_up", GLFW.GLFW_KEY_EQUAL, cat);
        fovDownKey = key("fov_down", GLFW.GLFW_KEY_MINUS, cat);
        galaxyKey = key("galaxy", GLFW.GLFW_KEY_G, cat);
        keystrokesKey = key("keystrokes", GLFW.GLFW_KEY_K, cat);
        blockDebugKey = key("block_entity_debug", GLFW.GLFW_KEY_B, cat);
        spawnerDebugKey = key("spawner_debug", GLFW.GLFW_KEY_P, cat);
        menuKey = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT, cat);
        BlockEntityDebug.register();
        StorageBlockEntityDebug.register();
        SpawnerDebug.register();

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                Identifier.fromNamespaceAndPath(ID, "keystrokes"),
                (graphics, delta) -> KeystrokesHud.render(graphics));
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category cat) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key." + ID + "." + name, InputConstants.Type.KEYSYM, code, cat));
    }

    private void tick(Minecraft mc) {
        float target = zoomKey.isDown() ? 1f : 0f;
        zoomProgress += (target - zoomProgress) * 0.35f;
        if (Math.abs(target - zoomProgress) < 0.001f) zoomProgress = target;

        while (fovUpKey.consumeClick()) {
            Friendx5Config.fov = Math.min(Friendx5Config.MAX_FOV, Friendx5Config.fov + 5);
            Friendx5Config.save();
            say(mc, "FOV: " + Friendx5Config.fov);
        }
        while (fovDownKey.consumeClick()) {
            Friendx5Config.fov = Math.max(Friendx5Config.MIN_FOV, Friendx5Config.fov - 5);
            Friendx5Config.save();
            say(mc, "FOV: " + Friendx5Config.fov);
        }
        while (galaxyKey.consumeClick()) {
            Friendx5Config.galaxySky = !Friendx5Config.galaxySky;
            Friendx5Config.save();
            say(mc, "Galaxy sky: " + (Friendx5Config.galaxySky ? "on" : "off"));
        }
        while (keystrokesKey.consumeClick()) {
            Friendx5Config.keystrokes = !Friendx5Config.keystrokes;
            Friendx5Config.save();
            say(mc, "Keystrokes: " + (Friendx5Config.keystrokes ? "on" : "off"));
        }

        while (blockDebugKey.consumeClick()) {
            Friendx5Config.blockEntityDebug = !Friendx5Config.blockEntityDebug;
            Friendx5Config.save();
            say(mc, "Block entity debug: " + (Friendx5Config.blockEntityDebug ? "on" : "off"));
        }

        BlockEntityDebug.tick(mc);
        StorageBlockEntityDebug.tick(mc);
        SpawnerDebug.tick(mc);
        while (spawnerDebugKey.consumeClick()) { Friendx5Config.spawnerDebug = !Friendx5Config.spawnerDebug; Friendx5Config.save(); say(mc, "Spawner debug: " + (Friendx5Config.spawnerDebug ? "on" : "off")); }
        while (menuKey.consumeClick()) { if (mc.screen == null) mc.setScreen(new ClientMenuScreen(null)); }
        KeystrokesHud.tick(mc);
    }

    private static void say(Minecraft mc, String msg) {
        if (mc.player != null) mc.player.displayClientMessage(Component.literal(msg), true);
    }
}
