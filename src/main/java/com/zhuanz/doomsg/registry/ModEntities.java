package com.zhuanz.doomsg.registry;

import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.entity.DoomEnderPearlEntity;
import com.zhuanz.doomsg.entity.DoomOrbEntity;
import com.zhuanz.doomsg.entity.BlackHoleFieldEntity;
import com.zhuanz.doomsg.entity.BlackHoleProjectileEntity;
import com.zhuanz.doomsg.entity.DragonBreathCloudEntity;
import com.zhuanz.doomsg.entity.DragonBreathEntity;
import com.zhuanz.doomsg.entity.FragGrenadeEntity;
import com.zhuanz.doomsg.entity.IceGrenadeEntity;
import com.zhuanz.doomsg.entity.NetherBurstEntity;
import com.zhuanz.doomsg.entity.NetherSkullEntity;
import com.zhuanz.doomsg.entity.SmokeBombEntity;
import com.zhuanz.doomsg.entity.SmokeCloudEntity;
import com.zhuanz.doomsg.entity.WitherStarBarrageEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DoomSG.MODID);

    public static final RegistryObject<EntityType<FragGrenadeEntity>> FRAG_GRENADE =
        ENTITIES.register("frag_grenade", () ->
            EntityType.Builder.<FragGrenadeEntity>of(FragGrenadeEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("frag_grenade"));

    public static final RegistryObject<EntityType<IceGrenadeEntity>> ICE_GRENADE =
        ENTITIES.register("ice_grenade", () ->
            EntityType.Builder.<IceGrenadeEntity>of(IceGrenadeEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("ice_grenade"));

    public static final RegistryObject<EntityType<DoomEnderPearlEntity>> ENDER_PEARL =
        ENTITIES.register("ender_pearl", () ->
            EntityType.Builder.<DoomEnderPearlEntity>of(DoomEnderPearlEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("ender_pearl"));

    public static final RegistryObject<EntityType<DragonBreathEntity>> DRAGON_BREATH =
        ENTITIES.register("dragon_breath", () ->
            EntityType.Builder.<DragonBreathEntity>of(DragonBreathEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("dragon_breath"));

    public static final RegistryObject<EntityType<DragonBreathCloudEntity>> DRAGON_BREATH_CLOUD =
        ENTITIES.register("dragon_breath_cloud", () ->
            EntityType.Builder.<DragonBreathCloudEntity>of(DragonBreathCloudEntity::new, MobCategory.MISC)
                .sized(1.0F, 1.0F).clientTrackingRange(8).updateInterval(20).fireImmune().build("dragon_breath_cloud"));

    public static final RegistryObject<EntityType<DoomOrbEntity>> DOOM_ORB =
        ENTITIES.register("doom_orb", () ->
            EntityType.Builder.<DoomOrbEntity>of(DoomOrbEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(2).fireImmune().build("doom_orb"));

    public static final RegistryObject<EntityType<NetherSkullEntity>> NETHER_SKULL =
        ENTITIES.register("nether_skull", () ->
            EntityType.Builder.<NetherSkullEntity>of(NetherSkullEntity::new, MobCategory.MISC)
                .sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(10).fireImmune().build("nether_skull"));

    public static final RegistryObject<EntityType<WitherStarBarrageEntity>> WITHER_STAR_BARRAGE =
        ENTITIES.register("wither_star_barrage", () ->
            EntityType.Builder.<WitherStarBarrageEntity>of(WitherStarBarrageEntity::new, MobCategory.MISC)
                .sized(0.1F, 0.1F).clientTrackingRange(8).updateInterval(20).build("wither_star_barrage"));

    public static final RegistryObject<EntityType<SmokeCloudEntity>> SMOKE_CLOUD =
        ENTITIES.register("smoke_cloud", () ->
            EntityType.Builder.<SmokeCloudEntity>of(SmokeCloudEntity::new, MobCategory.MISC)
                .sized(1.0F, 1.0F).clientTrackingRange(8).updateInterval(20).fireImmune().build("smoke_cloud"));

    public static final RegistryObject<EntityType<SmokeBombEntity>> SMOKE_BOMB =
        ENTITIES.register("smoke_bomb", () ->
            EntityType.Builder.<SmokeBombEntity>of(SmokeBombEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("smoke_bomb"));

    public static final RegistryObject<EntityType<NetherBurstEntity>> NETHER_BURST =
        ENTITIES.register("nether_burst", () ->
            EntityType.Builder.<NetherBurstEntity>of(NetherBurstEntity::new, MobCategory.MISC)
                .sized(0.1F, 0.1F).clientTrackingRange(8).updateInterval(20).fireImmune().build("nether_burst"));

    public static final RegistryObject<EntityType<BlackHoleProjectileEntity>> BLACK_HOLE_PROJECTILE =
        ENTITIES.register("black_hole_projectile", () ->
            EntityType.Builder.<BlackHoleProjectileEntity>of(BlackHoleProjectileEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("black_hole_projectile"));

    public static final RegistryObject<EntityType<BlackHoleFieldEntity>> BLACK_HOLE_FIELD =
        ENTITIES.register("black_hole_field", () ->
            EntityType.Builder.<BlackHoleFieldEntity>of(BlackHoleFieldEntity::new, MobCategory.MISC)
                .sized(1.0F, 1.0F).clientTrackingRange(8).updateInterval(20).fireImmune().build("black_hole_field"));

    private ModEntities() {}
}
