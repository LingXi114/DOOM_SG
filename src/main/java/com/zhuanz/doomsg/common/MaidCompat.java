package com.zhuanz.doomsg.common;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.fml.ModList;

/**
 * Soft integration with the "Touhou Little Maid" (车万女仆) mod. When that mod is
 * installed, its maid ({@code touhou_little_maid:maid}) is fully immune to every
 * DOOM SG damage source and debuff. The check degrades to a no-op when the mod is
 * absent, so there is no hard dependency.
 */
public final class MaidCompat {

    public static final String MOD_ID = "touhou_little_maid";
    public static final String MAID_PATH = "maid";

    private static volatile Boolean loaded;

    private static boolean modLoaded() {
        if (loaded == null) {
            loaded = ModList.get().isLoaded(MOD_ID);
        }
        return loaded;
    }

    /** True if this entity is a Touhou Little Maid. */
    public static boolean isMaid(Entity entity) {
        if (entity == null || !modLoaded()) return false;
        var key = EntityType.getKey(entity.getType());
        return key != null && MOD_ID.equals(key.getNamespace()) && MAID_PATH.equals(key.getPath());
    }

    /** True if this entity is a Touhou Little Maid that should ignore all DOOM SG effects. */
    public static boolean isImmune(Entity entity) {
        return isMaid(entity);
    }

    private MaidCompat() {}
}
