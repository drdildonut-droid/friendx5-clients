package dev.friendx5client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;

/** Highlights supported storage block entities in currently loaded chunks, within 128 blocks. */
public final class StorageBlockEntityDebug {
    private static final double RADIUS_SQUARED = 128.0 * 128.0;
    private static final List<Entry> FOUND = new ArrayList<>();
    private static int ticks;
    private record Entry(BlockPos pos, int color) {}
    private StorageBlockEntityDebug() {}

    public static void register() { WorldRenderEvents.AFTER_ENTITIES.register(StorageBlockEntityDebug::render); }

    public static void tick(Minecraft mc) {
        if (!Friendx5Config.storageBlockDebug || mc.level == null || mc.player == null) { FOUND.clear(); ticks = 0; return; }
        if (++ticks < 10) return;
        ticks = 0; FOUND.clear();
        BlockPos origin = mc.player.blockPosition();
        for (BlockEntity be : mc.level.getBlockEntities().values()) {
            BlockPos pos = be.getBlockPos();
            if (pos.distToCenterSqr(mc.player.position()) > RADIUS_SQUARED) continue;
            int color = colorFor(mc.level.getBlockState(pos).getBlock());
            if (color != 0) FOUND.add(new Entry(pos.immutable(), color));
        }
    }

    private static int colorFor(Block block) {
        if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) return 0xFFFFC928;
        if (block == Blocks.ENDER_CHEST) return 0xFFB45CFF;
        if (block == Blocks.HOPPER) return 0xFF42D9D0;
        if (block == Blocks.SMOKER) return 0xFFFF7043;
        if (block instanceof ShulkerBoxBlock) return 0xFF54E36A;
        return 0;
    }

    private static void render(WorldRenderContext context) {
        if (!Friendx5Config.storageBlockDebug || FOUND.isEmpty()) return;
        var matrices = context.matrixStack();
        if (matrices == null || context.consumers() == null) return;
        VertexConsumer lines = context.consumers().getBuffer(RenderType.lines());
        Vec3 camera = context.camera().position();
        matrices.pushPose(); matrices.translate(-camera.x, -camera.y, -camera.z);
        for (Entry entry : FOUND) {
            int c = entry.color();
            LevelRenderer.renderLineBox(matrices, lines, new AABB(entry.pos()).inflate(0.002),
                ((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f, 1f);
        }
        matrices.popPose();
    }
}
