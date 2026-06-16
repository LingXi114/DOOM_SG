package com.zhuanz.doomsg.common;

import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;

/** Helpers for building colored dust particles from hex config strings. */
public final class Particles {

    /** Build a colored dust particle from a hex RGB string like "FF8000" (or "#FF8000"). */
    public static DustParticleOptions dust(String hex, float scale) {
        int rgb = parse(hex);
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        return new DustParticleOptions(new Vector3f(r, g, b), scale);
    }

    private static int parse(String hex) {
        if (hex == null) return 0xFFFFFF;
        String h = hex.startsWith("#") ? hex.substring(1) : hex;
        try {
            return Integer.parseInt(h, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return 0xFFFFFF;
        }
    }

    private Particles() {}
}
