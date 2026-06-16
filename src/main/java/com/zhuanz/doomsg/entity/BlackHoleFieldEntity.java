package com.zhuanz.doomsg.entity;

import com.zhuanz.doomsg.common.Abilities;
import com.zhuanz.doomsg.common.Particles;
import com.zhuanz.doomsg.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.UUID;

/**
 * Black hole gravity field: each tick pulls non-player living entities toward its center and draws a
 * purple ring that contracts from {@code radius} to 0 over {@code lifeTicks}. Invisible
 * (NoopRenderer), transient (not saved). Spawned by {@code Abilities.blackHoleImpact}.
 */
public class BlackHoleFieldEntity extends Entity {

    private int lifeTicks = 100;
    private double radius = 4.0D;
    private int age = 0;
    private boolean finisher = false;
    private UUID ownerUUID;

    public BlackHoleFieldEntity(EntityType<? extends BlackHoleFieldEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public BlackHoleFieldEntity(Level level, double x, double y, double z) {
        this(ModEntities.BLACK_HOLE_FIELD.get(), level);
        this.setPos(x, y, z);
    }

    public void configure(LivingEntity owner, double radius, int lifeTicks, boolean finisher) {
        this.radius = radius;
        this.lifeTicks = lifeTicks;
        this.finisher = finisher;
        if (owner != null) this.ownerUUID = owner.getUUID();
    }

    private Entity owner() {
        if (ownerUUID != null && level() instanceof ServerLevel s) return s.getEntity(ownerUUID);
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        age++;
        if (age >= lifeTicks) {
            if (finisher) Abilities.blackHoleFinisher(level(), owner(), position());  // 尾杀: explode at the end
            this.discard();
            return;
        }

        double frac = 1.0D - (double) age / lifeTicks;       // ring + pull contract together
        if (level() instanceof ServerLevel s) emitRing(s, radius * frac);
        Abilities.blackHolePull(level(), owner(), position(), radius * frac);
    }

    private void emitRing(ServerLevel s, double r) {
        if (r < 0.1D) return;
        int steps = (int) Math.max(16, r * 16);
        for (int i = 0; i < steps; i++) {
            double a = (2.0D * Math.PI) * i / steps;
            s.sendParticles(Particles.dust("A020F0", 1.4F),
                getX() + Math.cos(a) * r, getY() + 0.15D, getZ() + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        double inner = r * 0.6D;
        if (inner > 0.15D) {
            int innerSteps = Math.max(8, steps / 2);
            for (int i = 0; i < innerSteps; i++) {
                double a = (2.0D * Math.PI) * i / innerSteps;
                s.sendParticles(Particles.dust("6000C0", 1.0F),
                    getX() + Math.cos(a) * inner, getY() + 0.1D, getZ() + Math.sin(a) * inner, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    protected void defineSynchedData() {
        // invisible, server-only
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.lifeTicks = tag.getInt("LifeTicks");
        this.radius = tag.getDouble("Radius");
        this.age = tag.getInt("Age");
        this.finisher = tag.getBoolean("Finisher");
        if (tag.hasUUID("Owner")) this.ownerUUID = tag.getUUID("Owner");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("LifeTicks", lifeTicks);
        tag.putDouble("Radius", radius);
        tag.putInt("Age", age);
        tag.putBoolean("Finisher", finisher);
        if (ownerUUID != null) tag.putUUID("Owner", ownerUUID);
    }

    @Override public boolean isPickable() { return false; }

    @Override public boolean isAttackable() { return false; }

    @Override public boolean shouldBeSaved() { return false; }
}
