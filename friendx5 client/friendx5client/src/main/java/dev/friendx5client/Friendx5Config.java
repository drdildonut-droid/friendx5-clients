package dev.friendx5client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Friendx5Config {
    public static final int MIN_FOV = 30;
    public static final int MAX_FOV = 160;

    public static int fov = 90;
    public static boolean galaxySky = true;
    public static boolean keystrokes = true;
    public static boolean retroTitle = true;
    public static boolean blockEntityDebug = false;
    public static boolean storageBlockDebug = false;
    public static boolean spawnerDebug = false;
    public static boolean usernameHider = false;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("friendx5client.properties");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        try (Reader r = Files.newBufferedReader(f)) {
            Properties p = new Properties();
            p.load(r);
            fov = Math.max(MIN_FOV, Math.min(MAX_FOV, Integer.parseInt(p.getProperty("fov", "90"))));
            galaxySky = Boolean.parseBoolean(p.getProperty("galaxySky", "true"));
            keystrokes = Boolean.parseBoolean(p.getProperty("keystrokes", "true"));
            retroTitle = Boolean.parseBoolean(p.getProperty("retroTitle", "true"));
            blockEntityDebug = Boolean.parseBoolean(p.getProperty("blockEntityDebug", "false"));
            storageBlockDebug = Boolean.parseBoolean(p.getProperty("storageBlockDebug", "false"));
            spawnerDebug = Boolean.parseBoolean(p.getProperty("spawnerDebug", "false"));
            usernameHider = Boolean.parseBoolean(p.getProperty("usernameHider", "false"));
        } catch (IOException | NumberFormatException ignored) {
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("fov", Integer.toString(fov));
        p.setProperty("galaxySky", Boolean.toString(galaxySky));
        p.setProperty("keystrokes", Boolean.toString(keystrokes));
        p.setProperty("retroTitle", Boolean.toString(retroTitle));
        p.setProperty("blockEntityDebug", Boolean.toString(blockEntityDebug));
        p.setProperty("storageBlockDebug", Boolean.toString(storageBlockDebug));
        p.setProperty("spawnerDebug", Boolean.toString(spawnerDebug));
        p.setProperty("usernameHider", Boolean.toString(usernameHider));
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "FriendX5 Client");
        } catch (IOException ignored) {
        }
    }

    private Friendx5Config() {}
}
