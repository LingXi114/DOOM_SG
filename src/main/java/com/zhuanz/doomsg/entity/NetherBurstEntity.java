package com.zhuanz.doomsg.entity;

import com.zhuanz.doomsg.common.Particles;
import com.zhuanz.doomsg.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * The Nether Star skull's ground burst: a timed, climbing eruption of black particles. Every
 * {@code INTERVAL} ticks (0.1s) it fires one ring, each ring 1 block higher than the last (from the
 * ground up to {@code RINGS} blocks); particles scatter outward and fall back down. Invisible
 * (NoopRenderer); transient (not saved). Spawned by {@code Abilities.netherStarImpact}.
 */
public class NetherBurstEntity extends Entity {

    private static final int INTERVAL = 2;   // 0.1s between rings
    private static final int RINGS = 5;      // climbs to 5 blocks

    private int currentRing = 0;
    private int cooldown = 0;                 // 0 => first ring fires immediately
    private int age = 0;

    public NetherBurstEntity(EntityType<? extends NetherBurstEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public NetherBurstEntity(Level level, double x, double y, double z) {
        this(ModEntities.NETHER_BURST.get(), level);
        this.setPos(x, y, z);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;

        age++;
        if (currentRing >= RINGS) {
            if (age > RINGS * INTERVAL + 20) this.discard(); // linger so the last falling particles finish
            return;
        }
        if (cooldown > 0) { cooldown--; return; }
        cooldown = INTERVAL;
        currentRing++;
        if (level() instanceof ServerLevel s) emitRing(s, currentRing);
    }

    /** Ring n: a black ring at height +n blocks, plus black particles that scatter and fall. */
    private void emitRing(ServerLevel s, int n) {
        double h = getY() + n;                          // each ring is 1 block higher = climbing eruption
        double r = 0.6D + n * 0.35D;                    // widens slightly as it climbs
        int steps = (int) Math.max(16, r * 16);
        for (int i = 0; i < steps; i++) {
            double a = (2.0D * Math.PI) * i / steps;
            s.sendParticles(Particles.dust("000000", 1.4F),
                getX() + Math.cos(a) * r, h, getZ() + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        // falling scatter: ash self-drifts down + spreads, black dust + dark smoke for body
        s.sendParticles(ParticleTypes.ASH, getX(), h, getZ(), (int) (r * 22), r, 0.3D, r, 0.02D);
        s.sendParticles(Particles.dust("000000", 1.1F), getX(), h, getZ(), (int) (r * 10), r * 0.8D, 0.2D, r * 0.8D, 0.0D);
        s.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), h, getZ(), (int) (r * 4), r * 0.5D, 0.1D, r * 0.5D, 0.01D);
    }

    @Override
    protected void defineSynchedData() {
        // invisible, server-only visuals
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.currentRing = tag.getInt("Ring");
        this.cooldown = tag.getInt("Cooldown");
        this.age = tag.getInt("Age");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Ring", currentRing);
        tag.putInt("Cooldown", cooldown);
        tag.putInt("Age", age);
    }

    @Override public boolean isPickable() { return false; }

    @Override public boolean isAttackable() { return false; }

    /** Pure transient VFX — never persist. */
    @Override public boolean shouldBeSaved() { return false; }
}
