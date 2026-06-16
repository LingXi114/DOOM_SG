package com.zhuanz.doomsg.client.slice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Procedural mob-slicing (the HBM technique, reimplemented for 1.20.1):
 * <ol>
 *   <li>capture the dead mob's posed model geometry into triangles via a custom {@link VertexConsumer}
 *       (no reflection / access transformers needed);</li>
 *   <li>CPU-clip every triangle against the cut plane into two halves;</li>
 *   <li>fill the cut cross-section with a convex-hull "cap" of molten triangles;</li>
 *   <li>hand the two halves to {@link ClientSliceManager} as physics-driven falling pieces.</li>
 * </ol>
 * Only works for vanilla-style {@code LivingEntityRenderer} mobs; anything else (GeckoLib, bespoke
 * renderers) falls through with no slice — the server-side gore + kill still happened.
 *
 * <p>Known v1 limitations (planned for a later pass): the per-renderer {@code scale()} hook is not
 * replicated, so size-scaled mobs (slimes, magma cubes, babies) slice at base scale; and the molten
 * cap is a single global convex hull of the cut points, so it bridges gaps between separate limbs
 * with a solid molten slab instead of capping each limb cross-section individually.
 */
public final class MeshSlicer {

    private static final float SLICE_SPEED = 0.18F;
    private static final int MAX_AGE = 50;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void onSlicePacket(int entityId, float nx, float ny, float nz, float px, float py, float pz) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity ent = mc.level.getEntity(entityId);
        if (!(ent instanceof LivingEntity entity)) return;

        List<SliceMesh.Tri> tris;
        ResourceLocation tex;
        try {
            EntityRenderDispatcher disp = mc.getEntityRenderDispatcher();
            EntityRenderer<?> renderer = disp.getRenderer(entity);
            if (!(renderer instanceof LivingEntityRenderer)) return;
            LivingEntityRenderer ler = (LivingEntityRenderer) renderer;
            tex = ler.getTextureLocation(entity);
            EntityModel model = ler.getModel();

            float pt = 1.0F;
            float bob = entity.tickCount + pt;
            // A freshly-killed mob poses its limbs neutral (vanilla zeroes these for !isAlive()).
            float limbSwing = 0F, limbAmount = 0F;
            if (entity.isAlive()) {
                limbAmount = Math.min(1.0F, entity.walkAnimation.speed(pt));
                limbSwing = entity.walkAnimation.position(pt);
                if (entity.isBaby()) limbSwing *= 3.0F;
            }
            float bodyYaw = Mth.rotLerp(pt, entity.yBodyRotO, entity.yBodyRot);
            float headYaw = Mth.rotLerp(pt, entity.yHeadRotO, entity.yHeadRot);
            float headPitch = Mth.lerp(pt, entity.xRotO, entity.getXRot());

            model.attackTime = entity.getAttackAnim(pt);
            model.riding = entity.isPassenger();
            model.young = entity.isBaby();
            try { model.prepareMobModel(entity, limbSwing, limbAmount, pt); } catch (Throwable ignored) {}
            model.setupAnim(entity, limbSwing, limbAmount, bob, headYaw - bodyYaw, headPitch);

            // Bake the standard living-entity transforms so geometry comes out in world-aligned
            // local space (origin at the entity's position, body yaw applied to the geometry).
            PoseStack ps = new PoseStack();
            ps.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
            ps.scale(-1.0F, -1.0F, 1.0F);
            ps.translate(0.0F, -1.501F, 0.0F);

            Capturer capturer = new Capturer();
            model.renderToBuffer(ps, capturer, 0x00F000F0, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
            if (capturer.n != 0) return; // model didn't emit clean quads; skip rather than scramble triangles
            tris = capturer.tris;
        } catch (Throwable t) {
            return;
        }
        if (tris.isEmpty()) return;

        // Cut plane in entity-local space (local axes == world axes; origin == entity position).
        Vec3 epos = entity.position();
        Vec3 normal = new Vec3(nx, ny, nz).normalize();
        Vec3 localPoint = new Vec3(px - epos.x, py - epos.y, pz - epos.z);
        float pd = (float) -(normal.x * localPoint.x + normal.y * localPoint.y + normal.z * localPoint.z);
        float[] plane = {(float) normal.x, (float) normal.y, (float) normal.z, pd};

        List<SliceMesh.Tri> side1 = new ArrayList<>();
        List<SliceMesh.Tri> side2 = new ArrayList<>();
        List<float[]> clipPts = new ArrayList<>();
        for (SliceMesh.Tri t : tris) clip(t, plane, side1, side2, clipPts);

        if (side1.isEmpty() || side2.isEmpty()) return; // plane missed the mesh -> no slice

        List<SliceMesh.Tri> cap = buildCap(clipPts, plane);

        // side1 is the +normal half; its exposed cut face points along -normal, so flip its cap
        // (winding + vertex normals) to match. side2's cap already faces +normal.
        spawnPiece(side1, flipCap(cap), tex, epos, normal, 1, entity);
        spawnPiece(side2, copyTris(cap), tex, epos, normal, -1, entity);

        entity.discard(); // hide the original; the halves take over
    }

    // ---------------------------------------------------------------- triangle-plane clipping

    private static void clip(SliceMesh.Tri t, float[] pl, List<SliceMesh.Tri> pos, List<SliceMesh.Tri> neg, List<float[]> clipPts) {
        SliceMesh.Vert[] vs = {t.a, t.b, t.c};
        float[] d = new float[3];
        for (int i = 0; i < 3; i++) d[i] = pl[0] * vs[i].x + pl[1] * vs[i].y + pl[2] * vs[i].z + pl[3];

        List<SliceMesh.Vert> posPoly = new ArrayList<>(4);
        List<SliceMesh.Vert> negPoly = new ArrayList<>(4);
        float[] crossA = null, crossB = null;
        for (int i = 0; i < 3; i++) {
            int j = (i + 1) % 3;
            float di = d[i], dj = d[j];
            if (di >= 0) posPoly.add(vs[i]); else negPoly.add(vs[i]);
            if ((di >= 0) != (dj >= 0)) {
                float tt = di / (di - dj);
                SliceMesh.Vert mid = lerp(vs[i], vs[j], tt);
                posPoly.add(mid);
                negPoly.add(mid);
                if (crossA == null) crossA = new float[]{mid.x, mid.y, mid.z};
                else crossB = new float[]{mid.x, mid.y, mid.z};
            }
        }
        fan(posPoly, pos);
        fan(negPoly, neg);
        if (crossA != null && crossB != null) {
            clipPts.add(crossA);
            clipPts.add(crossB);
        }
    }

    private static SliceMesh.Vert lerp(SliceMesh.Vert a, SliceMesh.Vert b, float t) {
        return new SliceMesh.Vert(
            a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t,
            a.u + (b.u - a.u) * t, a.v + (b.v - a.v) * t,
            a.nx + (b.nx - a.nx) * t, a.ny + (b.ny - a.ny) * t, a.nz + (b.nz - a.nz) * t);
    }

    private static void fan(List<SliceMesh.Vert> poly, List<SliceMesh.Tri> out) {
        for (int i = 1; i + 1 < poly.size(); i++) {
            out.add(new SliceMesh.Tri(poly.get(0).copy(), poly.get(i).copy(), poly.get(i + 1).copy()));
        }
    }

    // ---------------------------------------------------------------- molten cap (convex hull on the plane)

    private static List<SliceMesh.Tri> buildCap(List<float[]> clipPts, float[] plane) {
        List<SliceMesh.Tri> cap = new ArrayList<>();
        List<float[]> pts = new ArrayList<>();
        for (float[] p : clipPts) {
            boolean dup = false;
            for (float[] q : pts) {
                if (Math.abs(p[0] - q[0]) < 1e-4 && Math.abs(p[1] - q[1]) < 1e-4 && Math.abs(p[2] - q[2]) < 1e-4) { dup = true; break; }
            }
            if (!dup) pts.add(p);
        }
        if (pts.size() < 3) return cap;

        Vec3 n = new Vec3(plane[0], plane[1], plane[2]);
        Vec3 t1 = (Math.abs(n.y) < 0.9D ? n.cross(new Vec3(0, 1, 0)) : n.cross(new Vec3(1, 0, 0))).normalize();
        Vec3 t2 = n.cross(t1).normalize();

        int m = pts.size();
        double[][] proj = new double[m][2];
        for (int i = 0; i < m; i++) {
            Vec3 p = new Vec3(pts.get(i)[0], pts.get(i)[1], pts.get(i)[2]);
            proj[i][0] = p.dot(t1);
            proj[i][1] = p.dot(t2);
        }
        Integer[] hull = convexHull(proj);
        if (hull.length < 3) return cap;

        float scale = 0.5F;
        for (int i = 1; i + 1 < hull.length; i++) {
            cap.add(new SliceMesh.Tri(
                capVert(pts.get(hull[0]), proj[hull[0]], plane, scale),
                capVert(pts.get(hull[i]), proj[hull[i]], plane, scale),
                capVert(pts.get(hull[i + 1]), proj[hull[i + 1]], plane, scale)));
        }
        return cap;
    }

    private static SliceMesh.Vert capVert(float[] p, double[] proj, float[] plane, float scale) {
        return new SliceMesh.Vert(p[0], p[1], p[2], (float) (proj[0] * scale), (float) (proj[1] * scale), plane[0], plane[1], plane[2]);
    }

    private static Integer[] convexHull(double[][] pts) {
        int n = pts.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> pts[a][0] != pts[b][0] ? Double.compare(pts[a][0], pts[b][0]) : Double.compare(pts[a][1], pts[b][1]));
        int[] hull = new int[2 * n];
        int k = 0;
        for (int i = 0; i < n; i++) {
            while (k >= 2 && cross(pts[hull[k - 2]], pts[hull[k - 1]], pts[idx[i]]) <= 0) k--;
            hull[k++] = idx[i];
        }
        for (int i = n - 2, t = k + 1; i >= 0; i--) {
            while (k >= t && cross(pts[hull[k - 2]], pts[hull[k - 1]], pts[idx[i]]) <= 0) k--;
            hull[k++] = idx[i];
        }
        Integer[] out = new Integer[Math.max(0, k - 1)];
        for (int i = 0; i < k - 1; i++) out[i] = hull[i];
        return out;
    }

    private static double cross(double[] o, double[] a, double[] b) {
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
    }

    // ---------------------------------------------------------------- piece assembly

    private static List<SliceMesh.Tri> copyTris(List<SliceMesh.Tri> src) {
        List<SliceMesh.Tri> out = new ArrayList<>(src.size());
        for (SliceMesh.Tri t : src) out.add(new SliceMesh.Tri(t.a.copy(), t.b.copy(), t.c.copy()));
        return out;
    }

    /** Copy a cap with reversed winding and negated normals (for the opposite half's cut face). */
    private static List<SliceMesh.Tri> flipCap(List<SliceMesh.Tri> src) {
        List<SliceMesh.Tri> out = new ArrayList<>(src.size());
        for (SliceMesh.Tri t : src) out.add(new SliceMesh.Tri(negN(t.a.copy()), negN(t.c.copy()), negN(t.b.copy())));
        return out;
    }

    private static SliceMesh.Vert negN(SliceMesh.Vert v) {
        v.nx = -v.nx; v.ny = -v.ny; v.nz = -v.nz;
        return v;
    }

    private static void offset(List<SliceMesh.Tri> tris, float cx, float cy, float cz) {
        for (SliceMesh.Tri t : tris) {
            for (SliceMesh.Vert v : new SliceMesh.Vert[]{t.a, t.b, t.c}) {
                v.x -= cx; v.y -= cy; v.z -= cz;
            }
        }
    }

    private static void spawnPiece(List<SliceMesh.Tri> body, List<SliceMesh.Tri> cap, ResourceLocation tex,
                                   Vec3 epos, Vec3 normal, int sign, LivingEntity entity) {
        double sx = 0, sy = 0, sz = 0;
        int cnt = 0;
        for (SliceMesh.Tri t : body) {
            for (SliceMesh.Vert v : new SliceMesh.Vert[]{t.a, t.b, t.c}) { sx += v.x; sy += v.y; sz += v.z; cnt++; }
        }
        if (cnt == 0) return;
        float ccx = (float) (sx / cnt), ccy = (float) (sy / cnt), ccz = (float) (sz / cnt);
        offset(body, ccx, ccy, ccz);
        offset(cap, ccx, ccy, ccz);

        var rand = entity.level().random;
        Vec3 worldPos = new Vec3(epos.x + ccx, epos.y + ccy, epos.z + ccz);
        Vec3 vel = normal.scale(sign * SLICE_SPEED).add(0, 0.08D + rand.nextDouble() * 0.06D, 0);
        Vec3 axis = normal.cross(new Vec3(0, 1, 0));
        if (axis.lengthSqr() < 1e-4) axis = new Vec3(1, 0, 0);
        axis = axis.normalize();
        Vector3f spinAxis = new Vector3f((float) axis.x, (float) axis.y, (float) axis.z);
        float spinSpeed = (float) ((rand.nextDouble() * 0.18D + 0.06D) * sign);

        ClientSliceManager.add(new SlicePiece(body, cap, tex, worldPos, vel, spinAxis, spinSpeed, MAX_AGE));
    }

    // ---------------------------------------------------------------- geometry capture

    /** Records every quad the model emits (4 vertices -> 2 triangles); ignores color/overlay/light. */
    private static final class Capturer implements VertexConsumer {
        final List<SliceMesh.Tri> tris = new ArrayList<>();
        private final SliceMesh.Vert[] quad = new SliceMesh.Vert[4];
        private int n = 0;
        private double cx, cy, cz;
        private float cu, cv, cnx, cny, cnz;

        @Override public VertexConsumer vertex(double x, double y, double z) { cx = x; cy = y; cz = z; return this; }
        @Override public VertexConsumer color(int r, int g, int b, int a) { return this; }
        @Override public VertexConsumer uv(float u, float v) { cu = u; cv = v; return this; }
        @Override public VertexConsumer overlayCoords(int u, int v) { return this; }
        @Override public VertexConsumer uv2(int u, int v) { return this; }
        @Override public VertexConsumer normal(float x, float y, float z) { cnx = x; cny = y; cnz = z; return this; }

        @Override public void endVertex() {
            quad[n++] = new SliceMesh.Vert((float) cx, (float) cy, (float) cz, cu, cv, cnx, cny, cnz);
            if (n == 4) {
                tris.add(new SliceMesh.Tri(quad[0].copy(), quad[1].copy(), quad[2].copy()));
                tris.add(new SliceMesh.Tri(quad[0].copy(), quad[2].copy(), quad[3].copy()));
                n = 0;
            }
        }

        @Override public void defaultColor(int r, int g, int b, int a) {}
        @Override public void unsetDefaultColor() {}
    }

    private MeshSlicer() {}
}
