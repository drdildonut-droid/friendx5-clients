# FriendX5 Client (Fabric, Minecraft 1.21.11)

Client-side only. No gameplay advantages.

## Build
Needs JDK 21.
    gradle wrapper --gradle-version latest
    ./gradlew build
Jar ends up in build/libs/. Drop it in your mods folder with Fabric API.

## Keys (rebindable)
- C: zoom (hold)
- = / -: FOV +5 / -5 (30 to 160)
- G: toggle galaxy sky
- K: toggle keystrokes
- B: toggle block/entity and redstone debug (128-block scan radius; refreshes every 40 ticks to reduce lag)\n  - Red vertical locator columns mark powered redstone dust, powered repeaters/comparators, lit redstone torches, redstone blocks, observers, extended pistons and moving pistons.

## If it fails to compile
Minecraft Minecraft renames things often. All GUI drawing is in KeystrokesHud.java,
the FOV hook is GameRendererMixin.java, the sky hook is ClientLevelMixin.java.
Mixins use require = 0, so a missing hook is skipped instead of crashing.

## Retro title screen
Replaces the main menu with a synthwave one (Singleplayer, Multiplayer, Options, Quit).
Set `retroTitle=false` in config/friendx5client.properties to get the vanilla menu back.


## FriendX5 menu and debug overlays
- Right Shift: open the FriendX5 menu.
- B: toggle the existing redstone debug overlay.
- P: toggle Spawner Debug. Spawners in client-loaded chunks are outlined and get a bright blue beam to the world's build-height ceiling; unloaded chunks cannot be scanned.
- Block Entity Debug can be toggled in the menu and highlights chests/trapped chests, hoppers, smokers, ender chests, and shulker boxes within 128 blocks. It only checks block entities in currently loaded chunks.

## Username Hider
The requested scope is HUD-only. Vanilla Minecraft does not normally show your own username in the standard HUD, and the exact HUD element to mask has not yet been specified. No username-hiding behavior is claimed in this build; it will need the target HUD element identified before it can be implemented accurately.
