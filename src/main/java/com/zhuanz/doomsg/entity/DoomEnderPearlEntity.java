package com.zhuanz.doomsg.entity;

import com.zhuanz.doomsg.common.Abilities;
import com.zhuanz.doomsg.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Ender pearl: leaves an ender (portal) trail; teleports owner to landing + bursts. */
public class DoomEnderPearlEntity extends ThrowableItemProjectile {

    /** Cannon tier captured when fired (scales impact damage + radius). */
    private int tier = 0;

    public DoomEnderPearlEntity(EntityType<? extends DoomEnderPearlEntity> type, Level level) {
        super(type, level);
    }

    public DoomEnderPearlEntity(Level level, LivingEntity shooter) {
        super(ModEntities.ENDER_PEARL.get(), shooter, level);
    }

    public void setTier(int tier) {
        this.tier = tier;
    }

    public int getTier() {
        return this.tier;
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CannonTier", this.tier);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("CannonTier")) this.tier = tag.getInt("CannonTier");
    }

    @Override
    protected Item getDefaultItem() {
        return Items.ENDER_PEARL;
    }

    @Override
    protected float getGravity() {
        return 0.03F;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            Vec3 land = result.getLocation();
            Abilities.enderImpact(this.level(), this.getOwner(), land, this.tier);
            this.discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel s && this.tickCount > 1) {
            s.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY(), this.getZ(), 4, 0.1D, 0.1D, 0.1D, 0.0D);
        }
        if (!this.level().isClientSide && this.tickCount > 200) {
            this.discard();
        }
    }
}
