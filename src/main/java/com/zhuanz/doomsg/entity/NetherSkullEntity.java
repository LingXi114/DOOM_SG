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

/**
 * A wither skull fired by the Nether Star barrage: flies straight (no gravity), trails black dust,
 * and bursts into an armor-bypassing magic explosion + Wither III on impact. Rendered as a floating
 * wither-skeleton skull item (ThrownItemRenderer), with the dark force shown via server particles.
 */
public class NetherSkullEntity extends ThrowableItemProjectile {

    /** Cannon tier captured when fired (scales explosion damage + radius). */
    private int tier = 0;

    public NetherSkullEntity(EntityType<? extends NetherSkullEntity> type, Level level) {
        super(type, level);
    }

    public NetherSkullEntity(Level level, LivingEntity shooter) {
        super(ModEntities.NETHER_SKULL.get(), shooter, level);
    }

    public void setTier(int tier) { this.tier = tier; }

    public int getTier() { return this.tier; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CannonTier", this.tier);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("CannonTier")) this.tier = tag.getInt("CannonTier");
    }

    @Override
    protected Item getDefaultItem() {
        return Items.WITHER_SKELETON_SKULL;
    }

    @Override
    protected float getGravity() {
        return 0.0F; // straight flight, like a wither skull
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            Abilities.netherStarImpact(this);
            this.discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel s && this.tickCount > 1) {
            s.sendParticles(Particles.dust("000000", 1.2F),
                this.getX(), this.getY(), this.getZ(), 4, 0.06D, 0.06D, 0.06D, 0.0D);
            s.sendParticles(ParticleTypes.SMOKE,
                this.getX(), this.getY(), this.getZ(), 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
        if (!this.level().isClientSide && this.tickCount > 200) {
            this.discard();
        }
    }
}
