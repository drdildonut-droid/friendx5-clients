package dev.friendx5client.mixin;

import dev.friendx5client.Friendx5Config;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    // Slowly drifting galaxy palette: deep purple -> royal blue -> magenta.
    private static final int[] PALETTE = {0x2B0B5E, 0x0B1E6B, 0x6B1B8A};

    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true, require = 0)
    private void friendx5client$sky(Vec3 pos, float partialTick, CallbackInfoReturnable<Integer> cir) {
        if (!Friendx5Config.galaxySky) return;

        double t = (System.currentTimeMillis() % 60000L) / 60000.0 * PALETTE.length;
        int i = (int) t % PALETTE.length;
        int j = (i + 1) % PALETTE.length;
        float f = (float) (t - Math.floor(t));
        int c = lerp(PALETTE[i], PALETTE[j], f);

        int original = cir.getReturnValue();
        cir.setReturnValue(0xFF000000 | lerp(original & 0xFFFFFF, c, 0.7f));
    }

    private static int lerp(int a, int b, float f) {
        int r = (int) (((a >> 16) & 255) * (1 - f) + ((b >> 16) & 255) * f);
        int g = (int) (((a >> 8) & 255) * (1 - f) + ((b >> 8) & 255) * f);
        int bl = (int) ((a & 255) * (1 - f) + (b & 255) * f);
        return (r << 16) | (g << 8) | bl;
    }
}
