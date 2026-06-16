package com.zhuanz.doomsg.entity;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.common.Particles;
import com.zhuanz.doomsg.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Invisible coordinator for the Nether Star barrage: fires one {@link NetherSkullEntity} every
 * {@code INTERVAL} ticks (0.3s) from its owner, each launched from the owner's CURRENT eye toward
 * their CURRENT look (so the volley tracks the owner as they move). Self-discards when the volley
 * is spent or the owner is gone. Rendered as nothing (NoopRenderer).
 */
public class WitherStarBarrageEntity extends Entity {

    private static final int INTERVAL = 6; // 0.3s between shots

    private UUID ownerUUID;
    private int tier = 0;
    private int shotsRemaining = 5;
    private int cooldown = 0; // 0 => first shot fires immediately

    public WitherStarBarrageEntity(EntityType<? extends WitherStarBarrageEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public WitherStarBarrageEntity(Level level, LivingEntity owner, int tier, int shots) {
        this(ModEntities.WITHER_STAR_BARRAGE.get(), level);
        this.ownerUUID = owner.getUUID();
        this.tier = tier;
        this.shotsRemaining = Math.max(1, shots);
        this.setPos(owner.getX(), owner.getY(), owner.getZ());
    }

    private LivingEntity owner() {
        if (ownerUUID != null && level() instanceof ServerLevel s && s.getEntity(ownerUUID) instanceof LivingEntity le) {
            return le;
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;

        LivingEntity owner = owner();
        if (owner == null || !owner.isAlive() || shotsRemaining <= 0) {
            this.discard();
            return;
        }
        this.setPos(owner.getX(), owner.getY(), owner.getZ()); // ride the owner for tracking/cleanup

        if (cooldown > 0) { cooldown--; return; }
        cooldown = INTERVAL;
        shotsRemaining--;
        fireOneSkull(owner);
    }

    /** The 5 fixed muzzle ports around the owner (x = right-offset, y = height above feet), one
     *  chosen at random per shot — so the volley fans out from around the firer, not dead-ahead. */
    private static final double[][] PORTS = {
        {0.0D, 2.5D}, {-1.5D, 1.75D}, {-1.5D, 0.5D}, {1.5D, 0.75D}, {1.5D, 0.5D}
    };

    private void fireOneSkull(LivingEntity owner) {
        Level level = level();
        Vec3 look = owner.getLookAngle().normalize();
        Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D));
        if (right.lengthSqr() < 1.0E-6D) right = new Vec3(1.0D, 0.0D, 0.0D);
        right = right.normalize();

        double[] port = PORTS[random.nextInt(PORTS.length)];
        Vec3 muzzle = owner.position()
            .add(right.scale(port[0]))   // left/right around the owner
            .add(0.0D, port[1], 0.0D)    // height above feet
            .add(look.scale(0.4D));      // nudge forward so it clears the body

        NetherSkullEntity skull = new NetherSkullEntity(level, owner);
        skull.setTier(tier);
        skull.setPos(muzzle.x, muzzle.y, muzzle.z);
        skull.shoot(look.x, look.y, look.z, Config.STAR_SPEED.get().floatValue(), 0.0F);
        level.addFreshEntity(skull);

        if (level instanceof ServerLevel s) {
            int steps = 16;
            for (int i = 0; i < steps; i++) {
                double a = (2.0D * Math.PI) * i / steps;
                s.sendParticles(Particles.dust("000000", 1.4F),
                    muzzle.x + Math.cos(a) * 0.4D, muzzle.y, muzzle.z + Math.sin(a) * 0.4D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            s.playSound(null, owner.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.8F, 1.2F);
        }
    }

    @Override
    protected void defineSynchedData() {
        // invisible, server-only
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.tier = tag.getInt("Tier");
        this.shotsRemaining = tag.getInt("Shots");
        this.cooldown = tag.getInt("Cooldown");
        if (tag.hasUUID("Owner")) this.ownerUUID = tag.getUUID("Owner");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Tier", tier);
        tag.putInt("Shots", shotsRemaining);
        tag.putInt("Cooldown", cooldown);
        if (ownerUUID != null) tag.putUUID("Owner", ownerUUID);
    }

    @Override public boolean isPickable() { return false; }

    @Override public boolean isAttackable() { return false; }
}
