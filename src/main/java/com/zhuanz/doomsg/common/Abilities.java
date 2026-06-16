package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.entity.BlackHoleFieldEntity;
import com.zhuanz.doomsg.entity.BlackHoleProjectileEntity;
import com.zhuanz.doomsg.entity.DoomEnderPearlEntity;
import com.zhuanz.doomsg.entity.DoomOrbEntity;
import com.zhuanz.doomsg.entity.DragonBreathEntity;
import com.zhuanz.doomsg.entity.FragGrenadeEntity;
import com.zhuanz.doomsg.entity.IceGrenadeEntity;
import com.zhuanz.doomsg.entity.NetherBurstEntity;
import com.zhuanz.doomsg.entity.NetherSkullEntity;
import com.zhuanz.doomsg.entity.SmokeBombEntity;
import com.zhuanz.doomsg.entity.SmokeCloudEntity;
import com.zhuanz.doomsg.entity.WitherStarBarrageEntity;
import com.zhuanz.doomsg.registry.ModEffects;
import com.zhuanz.doomsg.registry.ModSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/** Server-side execution of every ability. */
public final class Abilities {

    public enum Type { FRAG, ICE, FLAME, ENDER, BLOOD_PUNCH, DRAGON_BREATH, WITHER_STAR, SMOKE_BOMB, BLACK_HOLE }

    public static void use(ServerPlayer player, Type type) {
        if (!Config.MOD_ENABLED.get()) return;
        switch (type) {
            case FRAG -> fireGrenade(player, true);
            case ICE -> fireGrenade(player, false);
            case FLAME -> flame(player);
            case ENDER -> ender(player);
            case BLOOD_PUNCH -> bloodPunch(player);
            case DRAGON_BREATH -> dragonBreath(player);
            case WITHER_STAR -> witherStarBarrage(player);
            case SMOKE_BOMB -> deploySmoke(player);
            case BLACK_HOLE -> blackHole(player);
        }
    }

    /** Map a slotted unlock item to the ability it triggers. */
    public static Optional<Type> forSlotItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Optional.empty();
        if (stack.is(Items.FIRE_CHARGE)) return Optional.of(Type.FRAG);
        if (stack.is(Items.BLUE_ICE)) return Optional.of(Type.ICE);
        if (stack.is(Items.LAVA_BUCKET)) return Optional.of(Type.FLAME);
        if (stack.is(Items.ENDER_PEARL)) return Optional.of(Type.ENDER);
        if (stack.is(Items.DRAGON_BREATH)) return Optional.of(Type.DRAGON_BREATH);
        if (stack.is(Items.NETHER_STAR)) return Optional.of(Type.WITHER_STAR);
        if (stack.is(Items.SAND)) return Optional.of(Type.SMOKE_BOMB);
        if (stack.is(Items.ECHO_SHARD)) return Optional.of(Type.BLACK_HOLE);
        return Optional.empty();
    }

    public static Item unlockItem(Type type) {
        return switch (type) {
            case FRAG -> Items.FIRE_CHARGE;
            case ICE -> Items.BLUE_ICE;
            case FLAME -> Items.LAVA_BUCKET;
            case ENDER -> Items.ENDER_PEARL;
            case DRAGON_BREATH -> Items.DRAGON_BREATH;
            case BLOOD_PUNCH -> Items.AIR;
            case WITHER_STAR -> Items.NETHER_STAR;
            case SMOKE_BOMB -> Items.SAND;
            case BLACK_HOLE -> Items.ECHO_SHARD;
        };
    }

    /** Keybinds are bound to cannon slots: fire whatever is loaded in that slot. */
    public static void useSlot(ServerPlayer player, int slot) {
        if (!Config.MOD_ENABLED.get()) return;
        Optional<ItemStack> cannon = CuriosIntegration.getShoulderCannon(player);
        if (cannon.isEmpty()) { notReady(player); return; }
        if (slot < 0 || slot >= CannonTier.slotCount(cannon.get())) { notReady(player); return; } // 4th slot only at max tier
        ItemStack item = CuriosIntegration.itemInSlot(cannon.get(), slot);
        Optional<Type> type = forSlotItem(item);
        if (type.isEmpty()) { notReady(player); return; }
        use(player, type.get());
    }

    private static double attackDamage(LivingEntity e) {
        var attr = e.getAttribute(Attributes.ATTACK_DAMAGE);
        return attr != null ? attr.getValue() : 0.0D;
    }

    // ---------------------------------------------------------------- shoulder-cannon gated

    private static void fireGrenade(ServerPlayer player, boolean frag) {
        Optional<ItemStack> cannon = CuriosIntegration.getShoulderCannon(player);
        var unlock = frag ? Items.FIRE_CHARGE : Items.BLUE_ICE;
        if (cannon.isEmpty() || !CuriosIntegration.unlocked(cannon.get(), unlock)) { notReady(player); return; }
        if (!hasAmmo(player, unlock)) { notReady(player); return; }

        int ability = frag ? Type.FRAG.ordinal() : Type.ICE.ordinal();
        if (!Charges.tryUse(player, ability)) { notReady(player); return; }
        consumeAmmo(player, unlock);

        Level level = player.level();
        Vec3 look = player.getLookAngle();
        float speed = (frag ? Config.FRAG_SPEED.get() : Config.ICE_SPEED.get()).floatValue();
        if (frag) {
            FragGrenadeEntity g = new FragGrenadeEntity(level, player);
            g.setTier(CannonTier.getTier(cannon.get()));
            g.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
            g.shoot(look.x, look.y, look.z, speed, 1.0F);
            level.addFreshEntity(g);
        } else {
            IceGrenadeEntity g = new IceGrenadeEntity(level, player);
            g.setTier(CannonTier.getTier(cannon.get()));
            g.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
            g.shoot(look.x, look.y, look.z, speed, 1.0F);
            level.addFreshEntity(g);
        }
        level.playSound(null, player.blockPosition(),
            (frag ? ModSounds.FRAG_FIRE : ModSounds.FREEZE_FIRE).get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void flame(ServerPlayer player) {
        Optional<ItemStack> cannon = CuriosIntegration.getShoulderCannon(player);
        if (cannon.isEmpty() || !CuriosIntegration.unlocked(cannon.get(), Items.LAVA_BUCKET)) { notReady(player); return; }
        if (!hasAmmo(player, Items.LAVA_BUCKET)) { notReady(player); return; }
        if (!Charges.tryUse(player, Type.FLAME.ordinal())) { notReady(player); return; }
        consumeAmmo(player, Items.LAVA_BUCKET);

        ServerLevel level = (ServerLevel) player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        int tier = CannonTier.getTier(cannon.get());
        double range = Config.FLAME_RANGE.get() + CannonTier.rangeBonus(tier);
        double mult = CannonTier.multiplier(tier);

        for (double d = 0.6D; d <= range; d += 0.5D) {
            Vec3 p = eye.add(look.scale(d));
            double spread = 0.12D * d;
            level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 6, spread, spread, spread, 0.01D);
            level.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 1, spread, spread, spread, 0.0D);
        }

        AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.5D);
        DamageSource src = level.damageSources().playerAttack(player);
        int burn = CannonTier.flameBurnSeconds(cannon.get());
        double damage = Config.FLAME_DAMAGE.get() * mult;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != player && t.isAlive() && !t.isSpectator() && !MaidCompat.isImmune(t))) {
            Vec3 to = e.position().add(0, e.getBbHeight() * 0.5D, 0).subtract(eye).normalize();
            if (to.dot(look) < 0.6D) continue;
            if (e.distanceToSqr(player) > (range + 1) * (range + 1)) continue;
            e.setSecondsOnFire(burn);
            // Mark BEFORE dealing damage so a lethal flame hit still triggers the kill-burst in LivingDeathEvent.
            net.minecraft.nbt.CompoundTag pd = e.getPersistentData();
            pd.putBoolean(CombatEvents.FLAMED_TAG, true);
            pd.putInt(CombatEvents.FLAME_TIER_TAG, tier);
            e.hurt(src, (float) damage);
        }
        level.playSound(null, player.blockPosition(), ModSounds.FLAMEBELCH.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void ender(ServerPlayer player) {
        Optional<ItemStack> cannon = CuriosIntegration.getShoulderCannon(player);
        if (cannon.isEmpty() || !CuriosIntegration.unlocked(cannon.get(), Items.ENDER_PEARL)) { notReady(player); return; }
        if (!hasAmmo(player, Items.ENDER_PEARL)) { notReady(player); return; }
        if (!Charges.tryUse(player, Type.ENDER.ordinal())) { notReady(player); return; }
        consumeAmmo(player, Items.ENDER_PEARL);

        Level level = player.level();
        DoomEnderPearlEntity pearl = new DoomEnderPearlEntity(level, player);
        pearl.setTier(CannonTier.getTier(cannon.get()));
        Vec3 look = player.getLookAngle();
        pearl.shoot(look.x, look.y, look.z, 3.0F, 1.0F); // doubled default launch speed
        level.addFreshEntity(pearl);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDER_PEARL_THROW, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void dragonBreath(ServerPlayer player) {
        Optional<ItemStack> cannon = CuriosIntegration.getShoulderCannon(player);
        if (cannon.isEmpty() || !CuriosIntegration.unlocked(cannon.get(), Items.DRAGON_BREATH)) { notReady(player); return; }
        if (!hasAmmo(player, Items.DRAGON_BREATH)) { notReady(player); return; }
        if (!Charges.tryUse(player, Type.DRAGON_BREATH.ordinal())) { notReady(player); return; }
        consumeAmmo(player, Items.DRAGON_BREATH);

        double mult = CannonTier.multiplier(cannon.get());
        int tier = CannonTier.getTier(cannon.get());
        double perPulse = (Config.DRAGON_DAMAGE.get() + attackDamage(player) * Config.DRAGON_ATK_SCALE.get())
            * mult * CannonTier.dragonDamageMult(cannon.get());

        Level level = player.level();
        DragonBreathEntity proj = new DragonBreathEntity(level, player);
        proj.setDamagePerPulse((float) perPulse);
        proj.setRangeBonus(CannonTier.rangeBonus(tier));
        proj.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
        Vec3 look = player.getLookAngle();
        proj.shoot(look.x, look.y, look.z, Config.DRAGON_SPEED.get().floatValue(), 1.0F);
        level.addFreshEntity(proj);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void witherStarBarrage(ServerPlayer player) {
        Optional<ItemStack> cannon = CuriosIntegration.getShoulderCannon(player);
        if (cannon.isEmpty() || !CuriosIntegration.unlocked(cannon.get(), Items.NETHER_STAR)) { notReady(player); return; }
        if (!hasAmmo(player, Items.NETHER_STAR)) { notReady(player); return; }
        if (!Charges.tryUse(player, Type.WITHER_STAR.ordinal())) { notReady(player); return; }
        consumeAmmo(player, Items.NETHER_STAR);

        Level level = player.level();
        int tier = CannonTier.getTier(cannon.get());
        int shots = CannonTier.starBarrageCount(cannon.get());
        WitherStarBarrageEntity barrage = new WitherStarBarrageEntity(level, player, tier, shots);
        level.addFreshEntity(barrage); // the coordinator fires the volley over the next ~5*0.3s
    }

    private static void deploySmoke(ServerPlayer player) {
        Optional<ItemStack> cannon = CuriosIntegration.getShoulderCannon(player);
        if (cannon.isEmpty() || !CuriosIntegration.unlocked(cannon.get(), Items.SAND)) { notReady(player); return; }
        if (!hasAmmo(player, Items.SAND)) { notReady(player); return; }
        if (!Charges.tryUse(player, Type.SMOKE_BOMB.ordinal())) { notReady(player); return; }
        consumeAmmo(player, Items.SAND);

        Level level = player.level();
        SmokeBombEntity bomb = new SmokeBombEntity(level, player);
        bomb.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
        Vec3 look = player.getLookAngle();
        bomb.shoot(look.x, look.y, look.z, 1.2F, 1.0F); // thrown like a grenade; bursts into smoke on landing
        level.addFreshEntity(bomb);
        level.playSound(null, player.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.9F, 0.7F);
    }

    /** A thrown smoke bomb bursting on impact: spawn the cloud + register it for mob-targeting blocking. */
    public static void smokeDeploy(ThrowableItemProjectile bomb) {
        Level level = bomb.level();
        Vec3 c = bomb.position();
        double radius = Config.SMOKE_RADIUS.get();
        int dur = Config.SMOKE_DURATION.get() * 20;
        SmokeEvents.add(level.dimension(), c, radius, level.getGameTime() + dur);
        SmokeCloudEntity cloud = new SmokeCloudEntity(level, c.x, c.y, c.z);
        cloud.configure(radius, dur);
        level.addFreshEntity(cloud);
        level.playSound(null, bomb.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    private static void blackHole(ServerPlayer player) {
        Optional<ItemStack> cannon = CuriosIntegration.getShoulderCannon(player);
        if (cannon.isEmpty() || !CuriosIntegration.unlocked(cannon.get(), Items.ECHO_SHARD)) { notReady(player); return; }
        if (!hasAmmo(player, Items.ECHO_SHARD)) { notReady(player); return; }
        if (!Charges.tryUse(player, Type.BLACK_HOLE.ordinal())) { notReady(player); return; }
        consumeAmmo(player, Items.ECHO_SHARD);

        Level level = player.level();
        BlackHoleProjectileEntity orb = new BlackHoleProjectileEntity(level, player);
        orb.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
        orb.setFinisher(CannonTier.hasBhFinisher(cannon.get()));
        Vec3 look = player.getLookAngle();
        orb.shoot(look.x, look.y, look.z, Config.BH_SPEED.get().floatValue(), 1.0F);
        level.addFreshEntity(orb);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDER_PEARL_THROW, SoundSource.PLAYERS, 0.9F, 0.6F);
    }

    /** A thrown black-hole orb landing: spawn the gravity field that pulls non-players to its center. */
    public static void blackHoleImpact(ThrowableItemProjectile proj) {
        Level level = proj.level();
        Vec3 c = proj.position();
        Entity owner = proj.getOwner();
        double radius = Config.BH_RADIUS.get();
        int dur = Config.BH_DURATION.get() * 20;
        boolean finisher = proj instanceof BlackHoleProjectileEntity bh && bh.isFinisher();
        BlackHoleFieldEntity field = new BlackHoleFieldEntity(level, c.x, c.y, c.z);
        field.configure(owner instanceof LivingEntity le ? le : null, radius, dur, finisher);
        level.addFreshEntity(field);
        if (level instanceof ServerLevel s) {
            s.sendParticles(Particles.dust("A020F0", 2.0F), c.x, c.y, c.z, 24, 0.3D, 0.3D, 0.3D, 0.0D);
            s.sendParticles(ParticleTypes.PORTAL, c.x, c.y, c.z, 40, 0.5D, 0.5D, 0.5D, 0.3D);
        }
        level.playSound(null, proj.blockPosition(), SoundEvents.PORTAL_TRIGGER, SoundSource.PLAYERS, 0.7F, 0.6F);
    }

    /** Pull non-player living entities toward the field center each tick (no damage, players exempt). */
    public static void blackHolePull(Level level, Entity owner, Vec3 center, double radius) {
        double pull = Config.BH_PULL.get();
        AABB box = new AABB(center.x - radius, center.y - radius, center.z - radius,
                            center.x + radius, center.y + radius, center.z + radius);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                t -> !(t instanceof Player) && t != owner && t.isAlive() && !t.isSpectator() && !MaidCompat.isImmune(t))) {
            double dx = center.x - e.getX();
            double dy = center.y - (e.getY() + e.getBbHeight() * 0.5D);
            double dz = center.z - e.getZ();
            double d2 = dx * dx + dy * dy + dz * dz;
            if (d2 > radius * radius || d2 < 1.0E-4D) continue;
            double d = Math.sqrt(d2);
            double frac = 1.0D - d / radius;                  // stronger nearer the center
            double accel = (0.4D + frac * frac) * pull;
            e.setDeltaMovement(e.getDeltaMovement().add(dx / d * accel, dy / d * accel, dz / d * accel));
            e.fallDistance = 0.0F;                            // don't punish the yank with fall damage
            e.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false)); // no fall-death after the pull ends
        }
    }

    /** Black hole finisher (max disc-fragment upgrade): a magic explosion when the field expires. */
    public static void blackHoleFinisher(Level level, Entity owner, Vec3 center) {
        double radius = Config.BH_FINISHER_RADIUS.get();
        double atk = owner instanceof LivingEntity le ? attackDamage(le) : 0.0D;
        double damage = Config.BH_FINISHER_DAMAGE.get() + atk * Config.BH_FINISHER_ATK_SCALE.get();
        DamageSource src = level.damageSources().magic();   // armor-bypassing
        AABB box = new AABB(center.x - radius, center.y - radius, center.z - radius,
                            center.x + radius, center.y + radius, center.z + radius);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != owner && t.isAlive() && !t.isSpectator() && !MaidCompat.isImmune(t))) {
            if (e.position().distanceToSqr(center) > radius * radius) continue;
            if (e instanceof Player && !Config.PVP_ENABLED.get()) continue;   // never friendly-fire unless PvP on
            e.hurt(src, (float) damage);
        }
        if (level instanceof ServerLevel s) {
            s.sendParticles(Particles.dust("A020F0", 2.2F), center.x, center.y, center.z, 50, radius * 0.4D, radius * 0.4D, radius * 0.4D, 0.05D);
            s.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        level.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 0.7F);
    }

    // ---------------------------------------------------------------- standalone

    private static void bloodPunch(ServerPlayer player) {
        Level level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        int wornTier = CuriosIntegration.getShoulderCannon(player).map(CannonTier::getTier).orElse(0);
        double radius = Config.BP_RADIUS.get() + CannonTier.rangeBonus(wornTier);
        double cosHalf = Math.cos(Math.toRadians(Config.BP_CONE_DEGREES.get() / 2.0D));

        AABB box = new AABB(eye.x - radius, eye.y - radius, eye.z - radius,
                            eye.x + radius, eye.y + radius, eye.z + radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
            e -> e != player && e.isAlive() && !e.isSpectator() && !MaidCompat.isImmune(e)
                 && inCone(eye, look, e, radius, cosHalf));

        if (targets.isEmpty()) { notReady(player); return; }              // no target in the cone -> cannot punch
        if (!Charges.tryUse(player, Type.BLOOD_PUNCH.ordinal())) { notReady(player); return; }

        double mult = CannonTier.multiplier(wornTier);
        double damage = (Config.BP_DAMAGE.get() + attackDamage(player) * Config.BP_ATK_SCALE.get()) * mult;
        DamageSource src = level.damageSources().playerAttack(player);
        int lifeMin = Config.LIFE_DROP_MIN.get();
        int lifeSpan = Math.max(1, Config.LIFE_DROP_MAX.get() - lifeMin + 1);
        for (LivingEntity e : targets) {
            e.hurt(src, (float) damage);                                  // true AoE, no knockback
            if (!(e instanceof Player) && e.isDeadOrDying()) {            // a Blood Punch kill drops life containers
                int n = lifeMin + player.getRandom().nextInt(lifeSpan);
                DoomOrbEntity.spawn(level, e.getX(), e.getY() + e.getBbHeight() * 0.5D, e.getZ(),
                    DoomOrbEntity.TYPE_LIFE, n, 8);
            }
        }

        if (level instanceof ServerLevel s) {
            // Player-centered sweep: a 120-degree, radius-3 horizontal arc of yellow + black glowing particles.
            Vec3 arcCenter = player.position().add(0.0D, player.getBbHeight() * 0.5D, 0.0D);
            double arcRadius = 3.0D;
            double half = Math.toRadians(60.0D);                       // 120-degree central angle
            double yaw = Math.toRadians(player.getYRot());
            Vec3 fwd = new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));   // horizontal facing
            int steps = 24;
            DustParticleOptions colA = Particles.dust(Config.BP_SWEEP_COLOR1.get(), 1.4F);
            DustParticleOptions colB = Particles.dust(Config.BP_SWEEP_COLOR2.get(), 1.1F);
            for (int i = 0; i <= steps; i++) {
                double a = -half + (2.0D * half) * i / steps;          // -60 deg -> +60 deg
                double ca = Math.cos(a), sa = Math.sin(a);
                Vec3 dir = new Vec3(fwd.x * ca - fwd.z * sa, 0.0D, fwd.x * sa + fwd.z * ca);
                Vec3 q = arcCenter.add(dir.scale(arcRadius));
                s.sendParticles(i % 2 == 0 ? colA : colB, q.x, q.y, q.z, 2, 0.04D, 0.10D, 0.04D, 0.0D);
                if (i % 4 == 0) {
                    s.sendParticles(ParticleTypes.END_ROD, q.x, q.y, q.z, 1, 0.02D, 0.02D, 0.02D, 0.01D);
                }
            }
        }
        level.playSound(null, player.blockPosition(), ModSounds.BLOODPUNCH_HIT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static boolean inCone(Vec3 eye, Vec3 look, LivingEntity e, double radius, double cosHalf) {
        Vec3 center = e.position().add(0.0D, e.getBbHeight() * 0.5D, 0.0D);
        Vec3 to = center.subtract(eye);
        double dist = to.length();
        if (dist > radius) return false;
        if (dist < 1.0E-4D) return true;
        return to.scale(1.0D / dist).dot(look) >= cosHalf;
    }

    // ---------------------------------------------------------------- impacts (called by entities)

    /** A single Nether Star skull bursting: armor-bypassing magic damage + Wither III in radius. */
    public static void netherStarImpact(ThrowableItemProjectile skull) {
        Level level = skull.level();
        Vec3 c = skull.position();
        int tier = skull instanceof NetherSkullEntity ns ? ns.getTier() : 0;
        double radius = Config.STAR_RADIUS.get() + CannonTier.starRadiusBonus(tier);
        Entity owner = skull.getOwner();
        double atk = owner instanceof LivingEntity le ? attackDamage(le) : 0.0D;
        double damage = (Config.STAR_DAMAGE.get() + atk * Config.STAR_ATK_SCALE.get())
            * CannonTier.multiplier(tier) * CannonTier.starDamageMult(tier);
        DamageSource src = owner instanceof LivingEntity le
            ? level.damageSources().indirectMagic(skull, le) : level.damageSources().magic();

        int witherAmp = Math.max(0, Config.STAR_WITHER_LEVEL.get() - 1);
        int witherDur = Config.STAR_WITHER_SECONDS.get() * 20;
        AABB box = new AABB(c.x - radius, c.y - radius, c.z - radius, c.x + radius, c.y + radius, c.z + radius);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != owner && t.isAlive() && !t.isSpectator() && !MaidCompat.isImmune(t))) {
            if (e.position().distanceToSqr(c) > radius * radius) continue;
            if (e instanceof Player && !Config.PVP_ENABLED.get()) continue;   // never friendly-fire unless PvP on
            e.hurt(src, (float) damage);
            if (witherDur > 0) e.addEffect(new MobEffectInstance(MobEffects.WITHER, witherDur, witherAmp));
        }
        if (level instanceof ServerLevel s) {
            s.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 1, 0.2D, 0.2D, 0.2D, 0.0D);
            s.sendParticles(ParticleTypes.SMOKE, c.x, c.y, c.z, 12, 0.3D, 0.2D, 0.3D, 0.02D);
        }
        // the climbing, falling black-particle eruption is driven over time by a transient entity
        level.addFreshEntity(new NetherBurstEntity(level, c.x, c.y, c.z));
        level.playSound(null, skull.blockPosition(), SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    public static void fragExplode(ThrowableItemProjectile grenade) {
        Level level = grenade.level();
        Vec3 c = grenade.position();
        int tier = grenade instanceof FragGrenadeEntity f ? f.getTier() : 0;
        double radius = Config.FRAG_RADIUS.get() + CannonTier.rangeBonus(tier);
        if (Config.GRENADE_BREAKS_BLOCKS.get()) {
            level.explode(grenade, c.x, c.y, c.z, (float) radius, Level.ExplosionInteraction.TNT);
        }
        Entity owner = grenade.getOwner();
        double atk = owner instanceof LivingEntity le ? attackDamage(le) : 0.0D;
        double damage = (Config.FRAG_DAMAGE.get() + atk * Config.FRAG_ATK_SCALE.get()) * CannonTier.multiplier(tier);
        DamageSource src = level.damageSources().explosion(grenade, owner);
        areaHurt(level, owner, src, c, radius, damage, 0.8D, true); // skipPlayers: never hurts players
        if (level instanceof ServerLevel s) {
            s.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 1, 0, 0, 0, 0);
        }
        level.playSound(null, grenade.blockPosition(), ModSounds.FRAG_EXPLODE.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
    }

    public static void iceExplode(ThrowableItemProjectile grenade) {
        Level level = grenade.level();
        Vec3 c = grenade.position();
        int tier = grenade instanceof IceGrenadeEntity ice ? ice.getTier() : 0;
        double radius = Config.ICE_RADIUS.get() + CannonTier.rangeBonus(tier);
        int dur = (Config.ICE_DEBUFF_SECONDS.get() + CannonTier.debuffBonusSeconds(tier)) * 20;
        int vulnAmp = CannonTier.vulnerabilityBonus(tier);   // Vulnerability I + (tier/5)

        // Fungal Infection: Spore synergy — longer debuffs + bonus damage, only vs infected creatures.
        Entity owner = grenade.getOwner();
        double atk = owner instanceof LivingEntity le ? attackDamage(le) : 0.0D;
        double sporeDamage = (Config.SPORE_DAMAGE.get() + atk * Config.SPORE_DAMAGE_SCALE.get()) * CannonTier.multiplier(tier);
        double sporeDurMult = Config.SPORE_DURATION_MULT.get();
        DamageSource sporeSrc = owner instanceof Player pl ? level.damageSources().playerAttack(pl) : level.damageSources().magic();

        AABB box = new AABB(c.x - radius, c.y - radius, c.z - radius, c.x + radius, c.y + radius, c.z + radius);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                t -> !(t instanceof Player) && t.isAlive() && !t.isSpectator() && !MaidCompat.isImmune(t))) {
            if (e.position().distanceToSqr(c) > radius * radius) continue;
            boolean spore = SporeCompat.isSpore(e);
            int d = spore ? (int) Math.round(dur * sporeDurMult) : dur;
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, d, 4));       // Slowness V
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, d, 4));                // Weakness V
            e.addEffect(new MobEffectInstance(ModEffects.VULNERABILITY.get(), d, vulnAmp)); // Vulnerability I+
            if (spore) {
                e.hurt(sporeSrc, (float) sporeDamage);                                   // bonus damage to infected only
            }
        }
        if (level instanceof ServerLevel s) {
            s.sendParticles(ParticleTypes.SNOWFLAKE, c.x, c.y, c.z, 70, radius * 0.4D, radius * 0.4D, radius * 0.4D, 0.02D);
            s.sendParticles(ParticleTypes.ITEM_SNOWBALL, c.x, c.y, c.z, 25, radius * 0.3D, radius * 0.3D, radius * 0.3D, 0.05D);
        }
        level.playSound(null, grenade.blockPosition(), ModSounds.FREEZE_EXPLODE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    /** Ender pearl arrival: teleport the owner here, grant i-frames, and burst (no block damage). */
    public static void enderImpact(Level level, Entity owner, Vec3 land, int tier) {
        if (owner instanceof ServerPlayer p) {
            p.connection.teleport(land.x, land.y, land.z, p.getYRot(), p.getXRot());
            p.resetFallDistance();
            p.invulnerableTime = Math.max(p.invulnerableTime, Config.ENDER_INVULN_TICKS.get());
            level.playSound(null, p.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        double atk = owner instanceof LivingEntity le ? attackDamage(le) : 0.0D;
        double damage = (Config.ENDER_DAMAGE.get() + atk * Config.ENDER_ATK_SCALE.get()) * CannonTier.multiplier(tier);
        double radius = Config.ENDER_RADIUS.get() + CannonTier.rangeBonus(tier);
        DamageSource src = owner instanceof Player pl ? level.damageSources().playerAttack(pl) : level.damageSources().magic();
        areaHurt(level, owner, src, land, radius, damage, 0.4D, !(owner instanceof Player)); // a maid's ender never hurts players
        if (level instanceof ServerLevel s) {
            s.sendParticles(ParticleTypes.PORTAL, land.x, land.y, land.z, 40, 0.6D, 0.6D, 0.6D, 0.3D);
            s.sendParticles(ParticleTypes.EXPLOSION, land.x, land.y, land.z, 5, 0.4D, 0.4D, 0.4D, 0.0D);
        }
    }

    /** One damage pulse from a lingering dragon's-breath cloud (skips players + immune maids). */
    public static void dragonCloudPulse(Level level, Entity owner, Vec3 center, double radius, double damage) {
        AABB box = new AABB(center.x - radius, center.y - radius, center.z - radius,
                            center.x + radius, center.y + radius, center.z + radius);
        DamageSource src = owner instanceof Player p ? level.damageSources().playerAttack(p) : level.damageSources().magic();
        // Effects are refreshed each pulse while inside, so they last as long as the entity stays in the cloud.
        int effDur = Config.DRAGON_TICK_INTERVAL.get() + 10;
        int slowAmp = Math.max(0, Config.DRAGON_SLOW_LEVEL.get() - 1);
        int witherAmp = Math.max(0, Config.DRAGON_WITHER_LEVEL.get() - 1);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != owner && t.isAlive() && !t.isSpectator() && !(t instanceof Player) && !MaidCompat.isImmune(t))) {
            if (e.position().distanceToSqr(center) > radius * radius) continue;
            e.hurt(src, (float) damage);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, effDur, slowAmp));
            e.addEffect(new MobEffectInstance(MobEffects.WITHER, effDur, witherAmp));
        }
    }

    // ---------------------------------------------------------------- helpers

    private static void areaHurt(Level level, Entity owner, DamageSource src, Vec3 center,
                                 double radius, double damage, double knockback, boolean skipPlayers) {
        AABB box = new AABB(center.x - radius, center.y - radius, center.z - radius,
                            center.x + radius, center.y + radius, center.z + radius);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != owner && t.isAlive() && !t.isSpectator() && !MaidCompat.isImmune(t))) {
            if (skipPlayers && e instanceof Player) continue;
            if (e.position().distanceToSqr(center) > radius * radius) continue;

            e.hurt(src, (float) damage);

            if (knockback > 0.0D) {
                Vec3 dir = e.position().add(0, e.getBbHeight() * 0.5D, 0).subtract(center);
                if (dir.lengthSqr() < 1.0E-4D) dir = new Vec3(0, 1, 0);
                dir = dir.normalize();
                e.push(dir.x * knockback, Math.max(0.2D, dir.y * knockback), dir.z * knockback);
                if (e instanceof ServerPlayer sp) sp.hurtMarked = true;
            }
        }
    }

    private static void notReady(ServerPlayer player) {
        player.playNotifySound(ModSounds.NOT_READY.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
    }

    /** With ammo-consumption enabled, true only if the player has the unlock item (creative is exempt). */
    private static boolean hasAmmo(ServerPlayer p, Item item) {
        if (!Config.CONSUME_AMMO.get() || p.getAbilities().instabuild) return true;
        return p.getInventory().contains(new ItemStack(item));
    }

    /** Consume one unlock item from the player's inventory (no-op if consumption off or creative). */
    private static void consumeAmmo(ServerPlayer p, Item item) {
        if (!Config.CONSUME_AMMO.get() || p.getAbilities().instabuild) return;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && s.is(item)) { s.shrink(1); return; }
        }
    }

    private Abilities() {}
}
