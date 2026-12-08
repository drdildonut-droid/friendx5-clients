package dev.friendx5client.mixin;

import dev.friendx5client.Friendx5Config;
import dev.friendx5client.screen.RetroTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    /** Swaps the vanilla title screen for the retro one. */
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true, require = 0)
    private Screen friendx5$swapTitle(Screen screen) {
        if (Friendx5Config.retroTitle && screen != null && screen.getClass() == TitleScreen.class) {
            return new RetroTitleScreen();
        }
        return screen;
    }
}
