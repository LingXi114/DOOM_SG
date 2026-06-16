package com.zhuanz.doomsg.entity;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.common.DoomArmor;
import com.zhuanz.doomsg.registry.ModEntities;
import com.zhuanz.doomsg.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

import java.util.List;

/**
 * A small XP-orb-style pickup spawned by the cannon: it falls, then flies toward and is absorbed
 * by a nearby player. Two flavors (synched so the client can render the right sprite):
 * <ul>
 *   <li>{@link #TYPE_ARMOR} – the flamethrower's armor shards; each adds {@code value} custom armor.</li>
 *   <li>{@link #TYPE_LIFE} – Blood Punch life containers; each heals {@code value * healFraction * maxHealth}.</li>
 * </ul>
 */
public class DoomOrbEntity extends Entity implements ItemSupplier {

    public static final int TYPE_ARMOR = 0;
    public static final int TYPE_LIFE = 1;

    private static final EntityDataAccessor<Integer> DATA_TYPE =
        SynchedEntityData.defineId(DoomOrbEntity.class, EntityDataSerializers.INT);

    private int value = 1;
    private int age = 0;
    private int maxAge = 6000;
    private Player following;

    public DoomOrbEntity(EntityType<? extends DoomOrbEntity> type, Level level) {
        super(type, level);
    }

    public DoomOrbEntity(Level level, double x, double y, double z, int orbType, int value) {
        this(ModEntities.DOOM_ORB.get(), level);
        setPos(x, y, z);
        this.entityData.set(DATA_TYPE, orbType);
        this.value = Math.max(1, value);
        this.maxAge = Config.ORB_LIFESPAN_SECONDS.get() * 20;
        // a small random "pop" off the corpse
        setDeltaMovement((this.random.nextDouble() - 0.5D) * 0.16D,
                         0.20D + this.random.nextDouble() * 0.12D,
                         (this.random.nextDouble() - 0.5D) * 0.16D);
        setYRot(this.random.nextFloat() * 360.0F);
    }

    public int orbType() {
        return this.entityData.get(DATA_TYPE);
    }

    /**
     * Spawn {@code total} worth of pickups at a point, split into at most {@code maxOrbs} orbs
     * (so a kill-burst is a handful of shards rather than dozens of entities), each carrying part
     * of the total value. No-op on the client or for non-positive totals.
     */
    public static void spawn(Level level, double x, double y, double z, int type, int total, int maxOrbs) {
        if (total <= 0 || level.isClientSide) return;
        int orbs = Math.max(1, Math.min(total, maxOrbs));
        int base = total / orbs;
        int rem = total % orbs;
        for (int i = 0; i < orbs; i++) {
            int v = base + (i < rem ? 1 : 0);
            if (v <= 0) continue;
            level.addFreshEntity(new DoomOrbEntity(level, x, y, z, type, v));
        }
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(orbType() == TYPE_LIFE ? ModItems.LIFE_CONTAINER.get() : ModItems.ARMOR_SHARD.get());
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_TYPE, TYPE_ARMOR);
    }

    @Override
    public void tick() {
        super.tick();

        this.xo = getX();
        this.yo = getY();
        this.zo = getZ();

        // gravity
        if (!isNoGravity()) {
            setDeltaMovement(getDeltaMovement().add(0.0D, -0.03D, 0.0D));
        }

        // fly toward a chosen player when close enough
        double range = Config.ORB_PICKUP_RANGE.get();
        if (this.following == null || !this.following.isAlive()
                || this.following.distanceToSqr(this) > range * range) {
            this.following = this.level().getNearestPlayer(this, range);
            if (this.following != null && (this.following.isSpectator() || !this.following.isAlive())) {
                this.following = null;
            }
        }
        if (this.following != null) {
            double dx = this.following.getX() - getX();
            double dy = this.following.getY() + this.following.getBbHeight() * 0.5D - getY();
            double dz = this.following.getZ() - getZ();
            double d2 = dx * dx + dy * dy + dz * dz;
            if (d2 > 1.0E-4D && d2 < range * range) {
                double dist = Math.sqrt(d2);
                double pull = (1.0D - dist / range);
                double accel = pull * pull * 0.12D;
                setDeltaMovement(getDeltaMovement().add(dx / dist * accel, dy / dist * accel, dz / dist * accel));
            }
        }

        this.move(MoverType.SELF, getDeltaMovement());
        float friction = 0.98F;
        if (this.onGround()) {
            friction = this.level().getBlockState(blockPosBelow()).getBlock().getFriction() * 0.98F;
        }
        setDeltaMovement(getDeltaMovement().multiply(friction, 0.98D, friction));
        if (this.onGround()) {
            setDeltaMovement(getDeltaMovement().multiply(1.0D, -0.9D, 1.0D));
        }

        if (!this.level().isClientSide) {
            // collect on contact — prefer the player it flew toward, else the nearest toucher
            List<Player> touching = this.level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(0.65D),
                p -> p.isAlive() && !p.isSpectator());
            if (!touching.isEmpty()) {
                Player target = (this.following != null && touching.contains(this.following)) ? this.following : null;
                if (target == null) {
                    double best = Double.MAX_VALUE;
                    for (Player p : touching) {
                        double d = p.distanceToSqr(this);
                        if (d < best) { best = d; target = p; }
                    }
                }
                collect(target);
                return;
            }
            if (++this.age >= this.maxAge) {
                discard();
            }
        }
    }

    private net.minecraft.core.BlockPos blockPosBelow() {
        return net.minecraft.core.BlockPos.containing(getX(), getBoundingBox().minY - 0.1D, getZ());
    }

    private void collect(Player p) {
        if (orbType() == TYPE_LIFE) {
            float heal = (float) (this.value * Config.LIFE_HEAL_FRACTION.get() * p.getMaxHealth());
            if (heal > 0f) p.heal(heal); // vanilla heal caps at maxHealth (overheal discarded)
            this.level().playSound(null, p.getX(), p.getY(), p.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.4F,
                1.4F + this.random.nextFloat() * 0.2F);
        } else {
            float perShard = (float) (Config.ARMOR_PER_SHARD_FRACTION.get() * p.getMaxHealth());
            DoomArmor.add(p, this.value * perShard); // each shard = perShardFraction of max health; capped, excess discarded
            this.level().playSound(null, p.getX(), p.getY(), p.getZ(),
                SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 0.5F,
                1.2F + this.random.nextFloat() * 0.2F);
        }
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false; // orbs are not damageable
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(DATA_TYPE, tag.getInt("OrbType"));
        this.value = Math.max(1, tag.getInt("Value"));
        this.age = tag.getInt("Age");
        this.maxAge = tag.contains("MaxAge") ? tag.getInt("MaxAge") : Config.ORB_LIFESPAN_SECONDS.get() * 20;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("OrbType", orbType());
        tag.putInt("Value", this.value);
        tag.putInt("Age", this.age);
        tag.putInt("MaxAge", this.maxAge);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
