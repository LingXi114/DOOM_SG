package com.zhuanz.doomsg.client.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Holds the active sliced halves, ticks their physics, and renders them each frame. */
public final class ClientSliceManager {

    public static final ResourceLocation CAP_TEXTURE = new ResourceLocation("doom_sg", "textures/entity/crucible_cap.png");
    private static final int MAX_PIECES = 64;

    private static final List<SlicePiece> PIECES = new ArrayList<>();

    public static void add(SlicePiece p) {
        if (PIECES.size() < MAX_PIECES) PIECES.add(p);
    }

    public static void clear() {
        PIECES.clear();
    }

    public static void tick() {
        Iterator<SlicePiece> it = PIECES.iterator();
        while (it.hasNext()) {
            if (!it.next().tick()) it.remove();
        }
    }

    public static void render(PoseStack poseStack, Vec3 cam, MultiBufferSource.BufferSource buffers) {
        if (PIECES.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        for (SlicePiece p : PIECES) {
            int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(p.pos));

            poseStack.pushPose();
            poseStack.translate(p.pos.x - cam.x, p.pos.y - cam.y, p.pos.z - cam.z);
            poseStack.mulPose(Axis.of(p.spinAxis).rotation(p.spin));
            PoseStack.Pose pose = poseStack.last();

            emit(buffers.getBuffer(RenderType.entityCutoutNoCull(p.texture)), pose, p.body, light);
            emit(buffers.getBuffer(RenderType.entityCutoutNoCull(CAP_TEXTURE)), pose, p.cap, LightTexture.FULL_BRIGHT);

            poseStack.popPose();
        }
    }

    private static void emit(VertexConsumer vc, PoseStack.Pose pose, List<SliceMesh.Tri> tris, int light) {
        Matrix4f mat = pose.pose();
        Matrix3f nm = pose.normal();
        for (SliceMesh.Tri t : tris) {
            put(vc, mat, nm, t.a, light);
            put(vc, mat, nm, t.b, light);
            put(vc, mat, nm, t.c, light);
        }
    }

    private static void put(VertexConsumer vc, Matrix4f mat, Matrix3f nm, SliceMesh.Vert v, int light) {
        vc.vertex(mat, v.x, v.y, v.z)
          .color(255, 255, 255, 255)
          .uv(v.u, v.v)
          .overlayCoords(OverlayTexture.NO_OVERLAY)
          .uv2(light)
          .normal(nm, v.nx, v.ny, v.nz)
          .endVertex();
    }

    private ClientSliceManager() {}
}
