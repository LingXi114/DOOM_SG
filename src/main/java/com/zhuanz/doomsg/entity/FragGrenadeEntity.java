package com.zhuanz.doomsg.entity;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.common.Abilities;
import com.zhuanz.doomsg.common.Particles;
import com.zhuanz.doomsg.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** Frag grenade: arcs, leaves a configurable-color particle trail, then explodes. */
public class FragGrenadeEntity extends ThrowableItemProjectile {

    /** Cannon tier captured when fired (scales explosion damage + radius). */
    private int tier = 0;

    public FragGrenadeEntity(EntityType<? extends FragGrenadeEntity> type, Level level) {
        super(type, level);
    }

    public FragGrenadeEntity(Level level, LivingEntity shooter) {
        super(ModEntities.FRAG_GRENADE.get(), shooter, level);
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
        return Items.FIRE_CHARGE;
    }

    @Override
    protected float getGravity() {
        return 0.05F;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            Abilities.fragExplode(this);
            this.discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel s && this.tickCount > 1) {
            s.sendParticles(Particles.dust(Config.FRAG_TRAIL_COLOR.get(), 1.0F),
                this.getX(), this.getY(), this.getZ(), 2, 0.03D, 0.03D, 0.03D, 0.0D);
        }
        if (!this.level().isClientSide && this.tickCount > 200) {
            this.discard();
        }
    }
}
