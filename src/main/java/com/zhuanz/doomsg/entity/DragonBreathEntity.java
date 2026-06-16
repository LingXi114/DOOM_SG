package com.zhuanz.doomsg.entity;

import com.zhuanz.doomsg.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Dragon's-breath bottle: flies, then bursts into a lingering {@link DragonBreathCloudEntity}. */
public class DragonBreathEntity extends ThrowableItemProjectile {

    /** Snapshot per-pulse damage (already includes attack scaling + cannon tier multiplier). */
    private float damagePerPulse = 1.0F;
    /** Extra cloud radius in blocks from the cannon's tier range bonus. */
    private int rangeBonus = 0;

    public DragonBreathEntity(EntityType<? extends DragonBreathEntity> type, Level level) {
        super(type, level);
    }

    public DragonBreathEntity(Level level, LivingEntity shooter) {
        super(ModEntities.DRAGON_BREATH.get(), shooter, level);
    }

    public void setDamagePerPulse(float d) {
        this.damagePerPulse = d;
    }

    public void setRangeBonus(int r) {
        this.rangeBonus = r;
    }

    @Override
    protected Item getDefaultItem() {
        return Items.DRAGON_BREATH;
    }

    @Override
    protected float getGravity() {
        return 0.04F;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level().isClientSide) return;

        Vec3 at = result.getLocation();
        DragonBreathCloudEntity cloud = new DragonBreathCloudEntity(level(), at.x, at.y, at.z);
        Entity owner = getOwner();
        cloud.configure(owner instanceof LivingEntity le ? le : null, damagePerPulse, rangeBonus);
        level().addFreshEntity(cloud);
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel s && this.tickCount > 1) {
            s.sendParticles(ParticleTypes.DRAGON_BREATH, getX(), getY(), getZ(), 3, 0.05D, 0.05D, 0.05D, 0.0D);
        }
        if (!level().isClientSide && this.tickCount > 200) {
            this.discard();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("DamagePerPulse", damagePerPulse);
        tag.putInt("RangeBonus", rangeBonus);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("DamagePerPulse")) this.damagePerPulse = tag.getFloat("DamagePerPulse");
        if (tag.contains("RangeBonus")) this.rangeBonus = tag.getInt("RangeBonus");
    }
}
