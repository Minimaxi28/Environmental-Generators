/*
 * Adapted from Torchmaster by Xalcon
 * https://github.com/Xalcon/TorchMaster/blob/mc/1.21.1/common/src/main/java/net/xalcon/torchmaster/client/VolumeRendererOverlay.java
 * Copyright (c) 2024 Xalcon, MIT License
 * See src/main/resources/THIRD_PARTY_LICENSES.txt
 */

package net.minimaxi.environmentalgenerators.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minimaxi.environmentalgenerators.world.level.block.EnvironmentalGeneratorBlock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class VolumeRendererOverlay {
    public static final int[] COLORS = {
            0xFFE53935, 0xFFFFA020, 0xFFF4D03F, 0xFFA0FF20, 0xFF43A047, 0xFF20FFA0,
            0xFF1E88E5, 0xFF3F51B5, 0xFFA020FF, 0xFFD81B60, 0xFFF06292, 0xFF9C27B0
    };

    private static final ResourceLocation FORCEFIELD =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/misc/forcefield.png");

    private record OverlayKey(ResourceLocation dimension, Vec3i pos) {
        OverlayKey(ResourceKey<Level> dim, Vec3i pos) { this(dim.location(), pos); }
    }

    public record OverlayInfo(int colorIndex, int range) {}

    private static final Map<OverlayKey, OverlayInfo> overlays = new HashMap<>();

    // ---------- state API (used by the settings screen) ----------

    public static boolean has(ResourceKey<Level> dim, Vec3i pos) {
        return overlays.containsKey(new OverlayKey(dim, pos));
    }

    public static void set(ResourceKey<Level> dim, Vec3i pos, int range) {
        int colorIndex = ThreadLocalRandom.current().nextInt(COLORS.length);
        overlays.put(new OverlayKey(dim, pos), new OverlayInfo(colorIndex, range));
    }

    public static void remove(ResourceKey<Level> dim, Vec3i pos) {
        overlays.remove(new OverlayKey(dim, pos));
    }

    public static void clearAll() {
        overlays.clear();
    }

    // ---------- per-frame entry point ----------

    public static void onRenderLevel(Camera camera) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;

        var toRemove = new ArrayList<OverlayKey>();

        for (var entry : overlays.entrySet()) {
            var key = entry.getKey();
            var info = entry.getValue();

            if (!key.dimension().equals(level.dimension().location())) continue;

            // Lazy cleanup: if the chunk is loaded and the block is gone, drop the overlay.
            // Break events aren't reliably received when out of range / other dimension.
            var blockPos = new BlockPos(key.pos());
            if (level.isLoaded(blockPos) && !(level.getBlockState(blockPos).getBlock() instanceof EnvironmentalGeneratorBlock)) {
                toRemove.add(key);
                continue;
            }

            int color = COLORS[info.colorIndex()];

            // big volume forcefield
            renderVolume(key.pos(), info.range(), color, camera);
            renderWireframe(key.pos(), info.range(), color, camera);

            // block forcefield
            renderLocation(key.pos(), color, camera);
            renderWireframe(key.pos(), 0, color, camera);

        }

        toRemove.forEach(overlays::remove);
    }

    // ---------- geometry ----------

    private static BoundingBox volume(Vec3i pos, int halfRange) {
        return BoundingBox.fromCorners(
                pos.offset(-halfRange, -halfRange, -halfRange),
                pos.offset(halfRange + 1, halfRange + 1, halfRange + 1));
    }

    private static boolean outOfView(BoundingBox vol, Camera cam) {
        int renderBlocks = Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
        return !volume(cam.getBlockPosition(), renderBlocks).intersects(vol);
    }

    private static void applyColor(int color) {
        RenderSystem.setShaderColor(
                (color >> 16 & 255) / 255f,
                (color >> 8 & 255) / 255f,
                (color & 255) / 255f,
                1f);
    }

    private static void resetState() {
        RenderSystem.enableCull();
        RenderSystem.polygonOffset(0f, 0f);
        RenderSystem.disablePolygonOffset();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.depthMask(true);
    }

    /** Six textured faces of an axis-aligned box. Coordinates are already camera-relative. */
    private static void addBoxQuads(BufferBuilder b, float x0, float x1, float y0, float y1, float z0, float z1, float u0, float u1) {
        // +X
        b.addVertex(x1, y0, z0).setUv(u1, u1);
        b.addVertex(x1, y0, z1).setUv(u1, u0);
        b.addVertex(x1, y1, z1).setUv(u0, u0);
        b.addVertex(x1, y1, z0).setUv(u0, u1);
        // -X
        b.addVertex(x0, y0, z0).setUv(u1, u1);
        b.addVertex(x0, y0, z1).setUv(u1, u0);
        b.addVertex(x0, y1, z1).setUv(u0, u0);
        b.addVertex(x0, y1, z0).setUv(u0, u1);
        // +Z
        b.addVertex(x0, y0, z1).setUv(u1, u1);
        b.addVertex(x1, y0, z1).setUv(u1, u0);
        b.addVertex(x1, y1, z1).setUv(u0, u0);
        b.addVertex(x0, y1, z1).setUv(u0, u1);
        // -Z
        b.addVertex(x0, y0, z0).setUv(u1, u1);
        b.addVertex(x1, y0, z0).setUv(u1, u0);
        b.addVertex(x1, y1, z0).setUv(u0, u0);
        b.addVertex(x0, y1, z0).setUv(u0, u1);
        // +Y
        b.addVertex(x0, y1, z0).setUv(u1, u1);
        b.addVertex(x1, y1, z0).setUv(u1, u0);
        b.addVertex(x1, y1, z1).setUv(u0, u0);
        b.addVertex(x0, y1, z1).setUv(u0, u1);
        // -Y
        b.addVertex(x0, y0, z0).setUv(u1, u1);
        b.addVertex(x1, y0, z0).setUv(u1, u0);
        b.addVertex(x1, y0, z1).setUv(u0, u0);
        b.addVertex(x0, y0, z1).setUv(u0, u1);
    }

    private static void line(BufferBuilder b, float x0, float y0, float z0, float x1, float y1, float z1) {
        b.addVertex(x0, y0, z0).setColor(0xFFFFFFFF);
        b.addVertex(x1, y1, z1).setColor(0xFFFFFFFF);
    }

    // ---------- passes ----------

    /** The big animated forcefield box (depth tested, so terrain hides it). Similar to vanilla's world border. */
    private static void renderVolume(Vec3i pos, int range, int color, Camera cam) {
        var vol = volume(pos, range);
        if (outOfView(vol, cam)) return;

        var c = cam.getPosition();
        float x0 = (float) (vol.minX() - c.x), x1 = (float) (vol.maxX() - c.x);
        float y0 = (float) (vol.minY() - c.y), y1 = (float) (vol.maxY() - c.y);
        float z0 = (float) (vol.minZ() - c.z), z1 = (float) (vol.maxZ() - c.z);

        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.setShaderTexture(0, FORCEFIELD);
        RenderSystem.depthMask(Minecraft.useShaderTransparency());
        applyColor(color);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.polygonOffset(-3f, -3f); // avoid z-fighting
        RenderSystem.enablePolygonOffset();
        RenderSystem.disableCull();           // visible from inside and outside

        float scroll = (Util.getMillis() % 3000L) / 3000f; // slide texture over 3s
        float tiles = (2 * range + 1);

        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        addBoxQuads(b, x0, x1, y0, y1, z0, z1, scroll, tiles + scroll);
        var mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);

        resetState();
    }

    /** 1-block glowing cube at the block, depth test OFF so it's visible through walls. */
    private static void renderLocation(Vec3i pos, int color, Camera cam) {
        var c = cam.getPosition();
        float x0 = (float) (pos.getX() - c.x), x1 = x0 + 1;
        float y0 = (float) (pos.getY() - c.y), y1 = y0 + 1;
        float z0 = (float) (pos.getZ() - c.z), z1 = z0 + 1;

        RenderSystem.enableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO); // additive
        RenderSystem.setShaderTexture(0, FORCEFIELD);
        RenderSystem.depthMask(Minecraft.useShaderTransparency());
        applyColor(color);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.polygonOffset(-3f, -3f);
        RenderSystem.enablePolygonOffset();
        RenderSystem.disableCull();

        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        addBoxQuads(b, x0, x1, y0, y1, z0, z1, 0f, 1f);
        var mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);

        resetState();
        RenderSystem.enableDepthTest(); // this pass disabled it; restore for whatever draws next
    }

    /** 12-edge wireframe. Color comes from the shader color multiplier (vertices are white). */
    private static void renderWireframe(Vec3i pos, int range, int color, Camera cam) {
        var vol = volume(pos, range);
        if (outOfView(vol, cam)) return;

        var c = cam.getPosition();
        float x0 = (float) (vol.minX() - c.x), x1 = (float) (vol.maxX() - c.x);
        float y0 = (float) (vol.minY() - c.y), y1 = (float) (vol.maxY() - c.y);
        float z0 = (float) (vol.minZ() - c.z), z1 = (float) (vol.maxZ() - c.z);

        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(Minecraft.useShaderTransparency());
        applyColor(color);
        RenderSystem.setShader(GameRenderer::getPositionShader);
        RenderSystem.polygonOffset(-3f, -3f);
        RenderSystem.enablePolygonOffset();
        RenderSystem.disableCull();

        var b = Tesselator.getInstance().begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        // bottom
        line(b, x0, y0, z0, x1, y0, z0); line(b, x1, y0, z0, x1, y0, z1);
        line(b, x1, y0, z1, x0, y0, z1); line(b, x0, y0, z1, x0, y0, z0);
        // top
        line(b, x0, y1, z0, x1, y1, z0); line(b, x1, y1, z0, x1, y1, z1);
        line(b, x1, y1, z1, x0, y1, z1); line(b, x0, y1, z1, x0, y1, z0);
        // verticals
        line(b, x0, y0, z0, x0, y1, z0); line(b, x1, y0, z0, x1, y1, z0);
        line(b, x1, y0, z1, x1, y1, z1); line(b, x0, y0, z1, x0, y1, z1);

        var mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);

        resetState();
    }
}