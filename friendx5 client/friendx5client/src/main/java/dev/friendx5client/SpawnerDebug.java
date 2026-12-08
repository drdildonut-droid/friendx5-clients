package dev.friendx5client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Locates spawners in client-loaded chunks and draws blue beams to build height. */
public final class SpawnerDebug {
    private static final List<BlockPos> FOUND = new ArrayList<>();
    private static int ticks;

    private SpawnerDebug() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(SpawnerDebug::render);
    }

    public static void tick(Minecraft mc) {
        if (!Friendx5Config.spawnerDebug || mc.level == null || mc.player == null) {
            FOUND.clear();
            ticks = 0;
            return;
        }
        if (++ticks < 20) return;
        ticks = 0;
        FOUND.clear();
        // getBlockEntities() contains block entities in chunks currently loaded by this client.
        for (BlockEntity blockEntity : mc.level.getBlockEntities().values()) {
            if (blockEntity instanceof SpawnerBlockEntity) {
                FOUND.add(blockEntity.getBlockPos().immutable());
            }
        }
    }

    private static void render(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (!Friendx5Config.spawnerDebug || mc.level == null || FOUND.isEmpty()) return;
        var matrices = context.matrixStack();
        if (matrices == null || context.consumers() == null) return;
        VertexConsumer lines = context.consumers().getBuffer(RenderType.lines());
        Vec3 camera = context.camera().position();
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        double ceiling = mc.level.getMaxY();
        for (BlockPos pos : FOUND) {
            // Bright blue outline at the spawner and a narrow vertical beam to build height.
            LevelRenderer.renderLineBox(matrices, lines, new AABB(pos).inflate(0.004),
                    0.05f, 0.25f, 1.0f, 1.0f);
            AABB beam = new AABB(pos.getX() + 0.46, pos.getY() + 0.5, pos.getZ() + 0.46,
                    pos.getX() + 0.54, ceiling, pos.getZ() + 0.54);
            LevelRenderer.renderLineBox(matrices, lines, beam, 0.05f, 0.25f, 1.0f, 1.0f);
        }
        matrices.popPose();
    }
}
