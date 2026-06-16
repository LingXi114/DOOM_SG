package com.zhuanz.doomsg.registry;

import com.zhuanz.doomsg.DoomSG;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
        DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, DoomSG.MODID);

    public static final RegistryObject<SoundEvent> FRAG_FIRE      = reg("equipment.frag_fire");
    public static final RegistryObject<SoundEvent> FRAG_EXPLODE   = reg("equipment.frag_explode");
    public static final RegistryObject<SoundEvent> FREEZE_FIRE    = reg("equipment.freeze_fire");
    public static final RegistryObject<SoundEvent> FREEZE_EXPLODE = reg("equipment.freeze_explode");
    public static final RegistryObject<SoundEvent> FLAMEBELCH     = reg("equipment.flamebelch");
    public static final RegistryObject<SoundEvent> GRENADE_READY  = reg("equipment.grenade_ready");
    public static final RegistryObject<SoundEvent> FLAMER_READY   = reg("equipment.flamer_ready");
    public static final RegistryObject<SoundEvent> NOT_READY      = reg("equipment.not_ready");
    public static final RegistryObject<SoundEvent> RELOAD_COMPLETE = reg("equipment.reload_complete");
    public static final RegistryObject<SoundEvent> BLOODPUNCH_HIT   = reg("equipment.bloodpunch_hit");
    public static final RegistryObject<SoundEvent> BLOODPUNCH_READY = reg("equipment.bloodpunch_ready");
    public static final RegistryObject<SoundEvent> CRUCIBLE_SWING     = reg("equipment.crucible_swing");
    public static final RegistryObject<SoundEvent> CRUCIBLE_NO_ENERGY = reg("equipment.crucible_no_energy");
    public static final RegistryObject<SoundEvent> CRUCIBLE_DEPLOY    = reg("equipment.crucible_deploy");
    public static final RegistryObject<SoundEvent> SYRINGE_INJECT     = reg("equipment.syringe_inject");

    private static RegistryObject<SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(DoomSG.MODID, name)));
    }

    private ModSounds() {}
}
