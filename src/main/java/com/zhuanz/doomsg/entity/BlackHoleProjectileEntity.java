package com.zhuanz.doomsg.entity;

import com.zhuanz.doomsg.common.Abilities;
import com.zhuanz.doomsg.common.Particles;
import com.zhuanz.doomsg.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** Black hole projectile: a small purple orb that bursts into a gravity field on impact. */
public class BlackHoleProjectileEntity extends ThrowableItemProjectile {

    public BlackHoleProjectileEntity(EntityType<? extends BlackHoleProjectileEntity> type, Level level) {
        super(type, level);
    }

    public BlackHoleProjectileEntity(Level level, LivingEntity shooter) {
        super(ModEntities.BLACK_HOLE_PROJECTILE.get(), shooter, level);
    }

    /** Whether the field this orb spawns gets the finisher explosion (max disc-fragment upgrade). */
    private boolean finisher = false;

    public void setFinisher(boolean f) { this.finisher = f; }

    public boolean isFinisher() { return this.finisher; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Finisher", this.finisher);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.finisher = tag.getBoolean("Finisher");
    }

    @Override
    protected Item getDefaultItem() {
        return Items.AMETHYST_SHARD; // purple visual
    }

    @Override
    protected float getGravity() {
        return 0.05F;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            Abilities.blackHoleImpact(this);
            this.discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel s && this.tickCount > 1) {
            s.sendParticles(Particles.dust("A020F0", 1.2F),
                this.getX(), this.getY(), this.getZ(), 4, 0.06D, 0.06D, 0.06D, 0.0D);
            s.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY(), this.getZ(), 1, 0.05D, 0.05D, 0.05D, 0.0D);
        }
        if (!this.level().isClientSide && this.tickCount > 200) {
            this.discard();
        }
    }
}
