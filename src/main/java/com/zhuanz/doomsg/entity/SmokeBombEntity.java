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

/** A thrown smoke bomb: arcs like a grenade, then bursts into a smoke cloud on impact. */
public class SmokeBombEntity extends ThrowableItemProjectile {

    public SmokeBombEntity(EntityType<? extends SmokeBombEntity> type, Level level) {
        super(type, level);
    }

    public SmokeBombEntity(Level level, LivingEntity shooter) {
        super(ModEntities.SMOKE_BOMB.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SAND;
    }

    @Override
    protected float getGravity() {
        return 0.04F;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            Abilities.smokeDeploy(this);
            this.discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel s && this.tickCount > 1) {
            s.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                this.getX(), this.getY(), this.getZ(), 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
        if (!this.level().isClientSide && this.tickCount > 200) {
            this.discard();
        }
    }
}
