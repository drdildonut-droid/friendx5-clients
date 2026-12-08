package dev.friendx5client.mixin;

import dev.friendx5client.Friendx5Client;
import dev.friendx5client.Friendx5Config;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    /** Replaces the vanilla FOV (capped at 110) with our own value, keeping sprint/effect scaling. */
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void friendx5client$fov(Camera camera, float partialTicks, boolean useFovSetting,
                                  CallbackInfoReturnable<Float> cir) {
        if (!useFovSetting) return;
        float base = Minecraft.getInstance().options.fov().get();
        if (base <= 0f) return;

        float ratio = cir.getReturnValue() / base;
        float zoom = 1f + (Friendx5Client.ZOOM_FACTOR - 1f) * Friendx5Client.zoomProgress;
        float out = Friendx5Config.fov / zoom * ratio;
        cir.setReturnValue(Math.max(5f, Math.min(170f, out)));
    }
}
