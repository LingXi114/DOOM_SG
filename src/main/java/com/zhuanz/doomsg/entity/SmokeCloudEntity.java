package com.zhuanz.doomsg.entity;

import com.zhuanz.doomsg.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * Visual smoke cloud for the smoke bomb. The mob-targeting block lives in
 * {@link com.zhuanz.doomsg.common.SmokeEvents} (a time-stamped server list); this entity only
 * emits smoke particles for {@code lifeTicks} and then expires. Rendered as nothing (NoopRenderer).
 */
public class SmokeCloudEntity extends Entity {

    private int lifeTicks = 300;
    private double radius = 5.0D;
    private int age = 0;

    public SmokeCloudEntity(EntityType<? extends SmokeCloudEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public SmokeCloudEntity(Level level, double x, double y, double z) {
        this(ModEntities.SMOKE_CLOUD.get(), level);
        this.setPos(x, y, z);
    }

    public void configure(double radius, int lifeTicks) {
        this.radius = radius;
        this.lifeTicks = lifeTicks;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (age++ >= lifeTicks) { this.discard(); return; }
        if (level() instanceof ServerLevel s) {
            // big, dense campfire smoke filling the cloud
            s.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 0.5D, getZ(),
                (int) (radius * 16), radius * 0.6D, radius * 0.4D, radius * 0.6D, 0.004D);
            s.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, getX(), getY() + 0.4D, getZ(),
                (int) (radius * 4), radius * 0.55D, 0.25D, radius * 0.55D, 0.003D);
        }
    }

    @Override
    protected void defineSynchedData() {
        // invisible, server-only visuals
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.lifeTicks = tag.getInt("LifeTicks");
        this.radius = tag.getDouble("Radius");
        this.age = tag.getInt("Age");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("LifeTicks", lifeTicks);
        tag.putDouble("Radius", radius);
        tag.putInt("Age", age);
    }

    @Override public boolean isPickable() { return false; }

    @Override public boolean isAttackable() { return false; }

    /** Targeting state lives in the in-memory SmokeEvents list, which is lost on restart; don't
     *  persist the visual either, so smoke and its mob-blinding effect always expire together. */
    @Override public boolean shouldBeSaved() { return false; }
}
