package com.zhuanz.doomsg.client.slice;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

/**
 * One falling half of a sliced mob: body triangles (drawn with the mob texture) and cap triangles
 * (the molten cut cross-section, drawn emissive). All triangle vertices are stored relative to the
 * piece's centroid, so the piece can be translated to {@link #pos} and spun about its own centre.
 */
public class SlicePiece {

    public final List<SliceMesh.Tri> body;
    public final List<SliceMesh.Tri> cap;
    public final ResourceLocation texture;

    public Vec3 pos;          // world position of the centroid
    public Vec3 vel;          // blocks per tick
    public final Vector3f spinAxis;
    public float spin;        // current angle (radians)
    public final float spinSpeed;
    public int age = 0;
    public final int maxAge;

    public SlicePiece(List<SliceMesh.Tri> body, List<SliceMesh.Tri> cap, ResourceLocation texture,
                      Vec3 pos, Vec3 vel, Vector3f spinAxis, float spinSpeed, int maxAge) {
        this.body = body;
        this.cap = cap;
        this.texture = texture;
        this.pos = pos;
        this.vel = vel;
        this.spinAxis = spinAxis;
        this.spinSpeed = spinSpeed;
        this.maxAge = maxAge;
    }

    /** Simple ballistic physics: drift apart, fall, spin. Returns false when the piece should die. */
    public boolean tick() {
        pos = pos.add(vel);
        vel = new Vec3(vel.x * 0.96D, vel.y - 0.045D, vel.z * 0.96D);
        spin += spinSpeed;
        age++;
        return age < maxAge;
    }
}
