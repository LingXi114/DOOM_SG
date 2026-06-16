package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.entity.DoomEnderPearlEntity;
import com.zhuanz.doomsg.entity.DragonBreathEntity;
import com.zhuanz.doomsg.entity.FragGrenadeEntity;
import com.zhuanz.doomsg.entity.IceGrenadeEntity;
import com.zhuanz.doomsg.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;

/**
 * Lets a Touhou Little Maid wearing the shoulder cannon (in any Curios slot) auto-fire its ammo at
 * her current attack target, by a fixed priority. NO compile dependency on Touhou Little Maid: maids
 * are detected by entity id ({@link MaidCompat}) and read via the Curios API + vanilla
 * {@code Mob.getTarget()}. The maid fires with UNLIMITED ammo; each ammo type uses its own cooldown,
 * tracked per-ammo in the maid's persistent data (no player Charges involved).
 */
@Mod.EventBusSubscriber(modid = DoomSG.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MaidCannonEvents {

    /**
     * Fire priority, high -> low: Ice > Flame > Blood Punch > Dragon > Frag > Ender — exactly the
     * user-specified maid priority. WITHER_STAR and SMOKE_BOMB are intentionally NOT auto-fired by
     * maids (smoke protects players not maids; the star was player-only by spec), so they are absent
     * here and from {@link #fire}'s switch (its default returns false).
     */
    private static final Abilities.Type[] PRIORITY = {
        Abilities.Type.ICE, Abilities.Type.FLAME, Abilities.Type.BLOOD_PUNCH,
        Abilities.Type.DRAGON_BREATH, Abilities.Type.FRAG, Abilities.Type.ENDER
    };

    private static final String CD_PREFIX = "doom_sg_maid_cd_";
    private static final String GLOBAL_CD_KEY = "doom_sg_maid_lastfire";

    @SubscribeEvent
    public static void onMaidTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        if (level.isClientSide) return;
        if (!Config.MOD_ENABLED.get() || !Config.MAID_ENABLED.get()) return;
        if (!(entity instanceof Mob maid) || !MaidCompat.isMaid(entity)) return; // instanceof first (cheap, skips players/items)

        LivingEntity target = maid.getTarget();
        if (target == null || !target.isAlive() || target == maid) return;

        Optional<ItemStack> cannonOpt = CuriosIntegration.getShoulderCannon(maid);
        if (cannonOpt.isEmpty()) return;
        ItemStack cannon = cannonOpt.get();

        long now = level.getGameTime();
        long lastGlobal = maid.getPersistentData().getLong(GLOBAL_CD_KEY);
        if (now - lastGlobal < Config.MAID_FIRE_INTERVAL.get()) return; // global anti-spam throttle (default 2s)

        for (Abilities.Type type : PRIORITY) {
            if (!isUnlocked(cannon, type)) continue;
            if (!ready(maid, cannon, type, now)) continue;
            if (fire(maid, cannon, type, target)) {
                stamp(maid, type, now);
                maid.getPersistentData().putLong(GLOBAL_CD_KEY, now);
                return; // at most one ammo per opportunity
            }
        }
    }

    private static boolean isUnlocked(ItemStack cannon, Abilities.Type type) {
        if (type == Abilities.Type.BLOOD_PUNCH) return true; // standalone, no unlock item
        return CuriosIntegration.unlocked(cannon, Abilities.unlockItem(type));
    }

    private static boolean ready(Mob maid, ItemStack cannon, Abilities.Type type, long now) {
        long last = maid.getPersistentData().getLong(CD_PREFIX + type.ordinal());
        int recharge = Math.max(1, (int) Math.round(
            Charges.rechargeOf(type.ordinal()) * CannonTier.cooldownFactor(CannonTier.getTier(cannon))));
        return last == 0L || (now - last) >= recharge;
    }

    private static void stamp(Mob maid, Abilities.Type type, long now) {
        maid.getPersistentData().putLong(CD_PREFIX + type.ordinal(), now);
    }

    private static double attackDamage(LivingEntity e) {
        var attr = e.getAttribute(Attributes.ATTACK_DAMAGE);
        return attr != null ? attr.getValue() : 0.0D;
    }

    /** Fire one ammo from the maid toward the target. Returns false if it could not (e.g. out of reach). */
    private static boolean fire(Mob maid, ItemStack cannon, Abilities.Type type, LivingEntity target) {
        Level level = maid.level();
        int tier = CannonTier.getTier(cannon);
        Vec3 from = maid.getEyePosition();
        Vec3 dir = target.getEyePosition().subtract(from);
        if (dir.lengthSqr() < 1.0E-6D) return false;
        dir = dir.normalize();

        switch (type) {
            case FRAG -> {
                FragGrenadeEntity g = new FragGrenadeEntity(level, maid);
                g.setTier(tier);
                g.setPos(from.x, from.y, from.z);
                g.shoot(dir.x, dir.y, dir.z, Config.FRAG_SPEED.get().floatValue(), 1.0F);
                level.addFreshEntity(g);
                play(maid, ModSounds.FRAG_FIRE.get());
                return true;
            }
            case ICE -> {
                IceGrenadeEntity g = new IceGrenadeEntity(level, maid);
                g.setTier(tier);
                g.setPos(from.x, from.y, from.z);
                g.shoot(dir.x, dir.y, dir.z, Config.ICE_SPEED.get().floatValue(), 1.0F);
                level.addFreshEntity(g);
                play(maid, ModSounds.FREEZE_FIRE.get());
                return true;
            }
            case DRAGON_BREATH -> {
                DragonBreathEntity proj = new DragonBreathEntity(level, maid);
                double perPulse = (Config.DRAGON_DAMAGE.get() + attackDamage(maid) * Config.DRAGON_ATK_SCALE.get())
                    * CannonTier.multiplier(tier) * CannonTier.dragonDamageMult(cannon);
                proj.setDamagePerPulse((float) perPulse);
                proj.setRangeBonus(CannonTier.rangeBonus(tier));
                proj.setPos(from.x, from.y, from.z);
                proj.shoot(dir.x, dir.y, dir.z, Config.DRAGON_SPEED.get().floatValue(), 1.0F);
                level.addFreshEntity(proj);
                play(maid, SoundEvents.ENDER_DRAGON_GROWL);
                return true;
            }
            case ENDER -> {
                DoomEnderPearlEntity pearl = new DoomEnderPearlEntity(level, maid); // maid doesn't teleport
                pearl.setTier(tier);
                pearl.setPos(from.x, from.y, from.z);
                pearl.shoot(dir.x, dir.y, dir.z, 3.0F, 1.0F);
                level.addFreshEntity(pearl);
                play(maid, SoundEvents.ENDER_PEARL_THROW);
                return true;
            }
            case FLAME -> {
                return maidFlame(maid, cannon, from, dir, tier, target);
            }
            case BLOOD_PUNCH -> {
                return maidBloodPunch(maid, from, dir, tier, target);
            }
            default -> {
                return false;
            }
        }
    }

    /** Maid flamethrower: a magic-damage cone toward the target (only if the target is in range). */
    private static boolean maidFlame(Mob maid, ItemStack cannon, Vec3 eye, Vec3 look, int tier, LivingEntity target) {
        Level level = maid.level();
        double range = Config.FLAME_RANGE.get() + CannonTier.rangeBonus(tier);
        double reach2 = (range + 1) * (range + 1);
        if (target.distanceToSqr(eye.x, eye.y, eye.z) > reach2) return false;

        double damage = Config.FLAME_DAMAGE.get() * CannonTier.multiplier(tier);
        int burn = CannonTier.flameBurnSeconds(cannon);
        DamageSource src = level.damageSources().magic();
        if (level instanceof ServerLevel s) {
            for (double d = 0.6D; d <= range; d += 0.5D) {
                Vec3 p = eye.add(look.scale(d));
                double spread = 0.12D * d;
                s.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 6, spread, spread, spread, 0.01D);
            }
        }
        AABB box = maid.getBoundingBox().expandTowards(look.scale(range)).inflate(1.5D);
        boolean hit = false;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != maid && t.isAlive() && !t.isSpectator()
                     && !(t instanceof Player) && !MaidCompat.isMaid(t))) {
            Vec3 raw = e.position().add(0, e.getBbHeight() * 0.5D, 0).subtract(eye);
            if (raw.lengthSqr() < 1.0E-6D) continue;
            if (raw.normalize().dot(look) < 0.6D) continue;
            if (e.distanceToSqr(eye.x, eye.y, eye.z) > reach2) continue;
            e.setSecondsOnFire(burn);
            CompoundTag pd = e.getPersistentData();
            pd.putBoolean(CombatEvents.FLAMED_TAG, true);
            pd.putInt(CombatEvents.FLAME_TIER_TAG, tier);
            e.hurt(src, (float) damage);
            hit = true;
        }
        if (hit) level.playSound(null, maid.blockPosition(), ModSounds.FLAMEBELCH.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        return hit;
    }

    /** Maid blood punch: a melee magic-damage cone; fires only if the target is within reach + cone. */
    private static boolean maidBloodPunch(Mob maid, Vec3 eye, Vec3 look, int tier, LivingEntity target) {
        Level level = maid.level();
        double radius = Config.BP_RADIUS.get() + CannonTier.rangeBonus(tier);
        if (target.distanceToSqr(eye.x, eye.y, eye.z) > radius * radius) return false;

        double cosHalf = Math.cos(Math.toRadians(Config.BP_CONE_DEGREES.get() / 2.0D));
        double damage = (Config.BP_DAMAGE.get() + attackDamage(maid) * Config.BP_ATK_SCALE.get()) * CannonTier.multiplier(tier);
        DamageSource src = level.damageSources().magic();
        AABB box = new AABB(eye.x - radius, eye.y - radius, eye.z - radius, eye.x + radius, eye.y + radius, eye.z + radius);
        boolean hit = false;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box,
                t -> t != maid && t.isAlive() && !t.isSpectator()
                     && !(t instanceof Player) && !MaidCompat.isMaid(t))) {
            Vec3 center = e.position().add(0, e.getBbHeight() * 0.5D, 0);
            Vec3 to = center.subtract(eye);
            double dist = to.length();
            if (dist > radius) continue;
            if (dist > 1.0E-4D && to.scale(1.0D / dist).dot(look) < cosHalf) continue;
            e.hurt(src, (float) damage);
            hit = true;
        }
        if (hit) {
            if (level instanceof ServerLevel s) {
                s.sendParticles(ParticleTypes.SWEEP_ATTACK, eye.x + look.x, eye.y, eye.z + look.z, 3, 0.3D, 0.2D, 0.3D, 0.0D);
            }
            level.playSound(null, maid.blockPosition(), ModSounds.BLOODPUNCH_HIT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return hit;
    }

    private static void play(Mob maid, net.minecraft.sounds.SoundEvent snd) {
        maid.level().playSound(null, maid.blockPosition(), snd, SoundSource.PLAYERS, 0.9F, 1.0F);
    }

    private MaidCannonEvents() {}
}
