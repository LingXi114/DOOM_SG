package com.zhuanz.doomsg.client.slice;

/** Tiny geometry holders for the procedural mesh-slice (position + UV + normal per vertex). */
public final class SliceMesh {

    public static final class Vert {
        public float x, y, z, u, v, nx, ny, nz;

        public Vert(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
            this.x = x; this.y = y; this.z = z;
            this.u = u; this.v = v;
            this.nx = nx; this.ny = ny; this.nz = nz;
        }

        public Vert copy() {
            return new Vert(x, y, z, u, v, nx, ny, nz);
        }
    }

    public static final class Tri {
        public final Vert a, b, c;

        public Tri(Vert a, Vert b, Vert c) {
            this.a = a; this.b = b; this.c = c;
        }
    }

    private SliceMesh() {}
}
