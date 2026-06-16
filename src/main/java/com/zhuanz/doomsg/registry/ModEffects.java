package com.zhuanz.doomsg.registry;

import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.effect.VulnerabilityEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {

    public static final DeferredRegister<MobEffect> EFFECTS =
        DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, DoomSG.MODID);

    public static final RegistryObject<MobEffect> VULNERABILITY =
        EFFECTS.register("vulnerability", VulnerabilityEffect::new);

    private ModEffects() {}
}
