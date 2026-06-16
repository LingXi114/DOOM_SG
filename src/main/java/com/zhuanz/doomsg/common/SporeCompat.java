package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.Config;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.fml.ModList;

/**
 * Soft integration with "Fungal Infection: Spore". Any entity whose registry namespace
 * matches the configured spore mod id ({@code spore} by default) is treated as infected:
 * the ice bomb's debuffs last longer on it and it takes bonus ice damage. The mod id is
 * configurable so it can be corrected without a rebuild; an empty id disables the hook.
 */
public final class SporeCompat {

    /** True if this entity belongs to the Fungal Infection: Spore mod (and that mod is loaded). */
    public static boolean isSpore(Entity entity) {
        if (entity == null) return false;
        String modId = Config.SPORE_MOD_ID.get();
        if (modId == null || modId.isEmpty() || !ModList.get().isLoaded(modId)) return false;
        ResourceLocation key = EntityType.getKey(entity.getType());
        return key != null && modId.equals(key.getNamespace());
    }

    private SporeCompat() {}
}
