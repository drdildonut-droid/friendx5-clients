package dev.friendx5client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;\nimport net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class BlockEntityDebug {
    private static final int RADIUS = 128;
    private static final int REFRESH_TICKS = 40;
    private static final List<Entry> FOUND = new ArrayList<>();\n    private static final List<BlockPos> REDSTONE = new ArrayList<>();
    private static int ticks;

    private record Entry(BlockPos pos, int color) {}
    private BlockEntityDebug() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(BlockEntityDebug::render);
    }

    public static void tick(Minecraft mc) {
        if (!Friendx5Config.blockEntityDebug || mc.level == null || mc.player == null) {
            FOUND.clear();
            ticks = 0;
            return;
        }
        if (++ticks < REFRESH_TICKS) return;
        ticks = 0;
        FOUND.clear();
        BlockPos center = mc.player.blockPosition();
        int minY = Math.max(mc.level.getMinY(), center.getY() - RADIUS);
        int maxY = Math.min(mc.level.getMaxY(), center.getY() + RADIUS);
        for (int x = center.getX() - RADIUS; x <= center.getX() + RADIUS; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = center.getZ() - RADIUS; z <= center.getZ() + RADIUS; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    int color = colorFor(mc.level.getBlockState(pos).getBlock());
                    if (color != 0) FOUND.add(new Entry(pos.immutable(), color));
                }
            }
        }
    }

    private static int colorFor(Block block) {
        if (block == Blocks.CHEST) return 0xFFFFC928;
        if (block == Blocks.ENDER_CHEST) return 0xFFB45CFF;
        if (block == Blocks.HOPPER) return 0xFF42D9D0;
        if (block == Blocks.FURNACE || block == Blocks.BLAST_FURNACE || block == Blocks.SMOKER)
            return 0xFFFF7043;
        return 0;
    }


    private static boolean isRedstoneActivity(BlockState state) {
        Block block = state.getBlock();

        // Powered redstone components.
        if (block == Blocks.REDSTONE_WIRE) {
            var power = state.getValue(net.minecraft.world.level.block.RedStoneWireBlock.POWER);
            if (power > 0) return true;
        }
        if (block == Blocks.REPEATER || block == Blocks.COMPARATOR) {
            if (state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED))
                return true;
        }
        if (block == Blocks.REDSTONE_TORCH || block == Blocks.REDSTONE_WALL_TORCH) {
            if (state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT))
                return true;
        }
        if (block == Blocks.REDSTONE_BLOCK || block == Blocks.OBSERVER || block == Blocks.MOVING_PISTON)
            return true;
        if (block == Blocks.PISTON || block == Blocks.STICKY_PISTON) {
            return state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EXTENDED);
        }
        return false;
    }
\n    private static void render(WorldRenderContext context) {
        if (!Friendx5Config.blockEntityDebug || FOUND.isEmpty()) return;
        var matrices = context.matrixStack();
        if (matrices == null || context.consumers() == null) return;
        VertexConsumer lines = context.consumers().getBuffer(RenderType.lines());
        Vec3 camera = context.camera().position();
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        for (Entry entry : FOUND) {
            int color = entry.color();
            LevelRenderer.renderLineBox(matrices, lines, new AABB(entry.pos()).inflate(0.002),
                    ((color >> 16) & 255) / 255f,
                    ((color >> 8) & 255) / 255f,
                    (color & 255) / 255f, 1.0f);
        }

        // Red vertical locator columns from the detected block to the build ceiling.
        int ceiling = mc.level.getMaxY();
        for (BlockPos pos : REDSTONE) {
            AABB column = new AABB(
                    pos.getX() + 0.485, pos.getY() + 0.5, pos.getZ() + 0.485,
                    pos.getX() + 0.515, ceiling, pos.getZ() + 0.515);
            LevelRenderer.renderLineBox(matrices, lines, column, 1.0f, 0.05f, 0.05f, 1.0f);
        }
        matrices.popPose();
    }
}
