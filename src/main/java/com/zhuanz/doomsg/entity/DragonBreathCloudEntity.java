package com.zhuanz.doomsg.entity;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.common.Abilities;
import com.zhuanz.doomsg.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * A stationary lingering cloud spawned where a dragon's-breath bottle bursts. Every
 * {@code tickInterval} ticks it deals {@code damagePerPulse} to living entities within
 * its radius (skipping players and immune maids), for {@code durationSeconds}. Rendered
 * client-side as nothing (a {@code NoopRenderer}); its visuals are server-spawned particles.
 */
public class DragonBreathCloudEntity extends Entity {

    private float damagePerPulse = 1.0F;
    private int lifeTicks = 200;
    private double radius = 3.0D;
    private int interval = 20;
    private int age = 0;
    private UUID ownerUUID;

    public DragonBreathCloudEntity(EntityType<? extends DragonBreathCloudEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public DragonBreathCloudEntity(Level level, double x, double y, double z) {
        this(ModEntities.DRAGON_BREATH_CLOUD.get(), level);
        this.setPos(x, y, z);
    }

    /** Configure the cloud from current config + a snapshot per-pulse damage + tier range bonus. */
    public void configure(LivingEntity owner, float damagePerPulse, int rangeBonus) {
        this.damagePerPulse = damagePerPulse;
        this.radius = Config.DRAGON_RADIUS.get() + Math.max(0, rangeBonus);
        this.interval = Math.max(1, Config.DRAGON_TICK_INTERVAL.get());
        this.lifeTicks = Config.DRAGON_DURATION_SECONDS.get() * 20;
        if (owner != null) this.ownerUUID = owner.getUUID();
    }

    private Entity owner() {
        if (ownerUUID != null && level() instanceof ServerLevel s) {
            return s.getEntity(ownerUUID);
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;

        if (age++ >= lifeTicks) {
            this.discard();
            return;
        }

        if (level() instanceof ServerLevel s) {
            s.sendParticles(ParticleTypes.DRAGON_BREATH,
                getX(), getY() + 0.1D, getZ(),
                (int) (radius * 12), radius * 0.6D, 0.25D, radius * 0.6D, 0.0D);
        }

        if (age % interval == 0) {
            Abilities.dragonCloudPulse(level(), owner(), position(), radius, damagePerPulse);
        }
    }

    @Override
    protected void defineSynchedData() {
        // No synched data: the entity is invisible and only acts server-side.
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.damagePerPulse = tag.getFloat("DamagePerPulse");
        this.lifeTicks = tag.getInt("LifeTicks");
        this.radius = tag.getDouble("Radius");
        this.interval = Math.max(1, tag.getInt("Interval"));
        this.age = tag.getInt("Age");
        if (tag.hasUUID("Owner")) this.ownerUUID = tag.getUUID("Owner");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("DamagePerPulse", damagePerPulse);
        tag.putInt("LifeTicks", lifeTicks);
        tag.putDouble("Radius", radius);
        tag.putInt("Interval", interval);
        tag.putInt("Age", age);
        if (ownerUUID != null) tag.putUUID("Owner", ownerUUID);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }
}
