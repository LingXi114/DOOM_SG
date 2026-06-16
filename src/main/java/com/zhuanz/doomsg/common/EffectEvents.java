package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Behavior of the custom "Vulnerability" (易伤) effect:
 *  - each level multiplies FINAL damage taken by (1 + perLevel),
 *  - the affected entity cannot perform any activity (movement + attacks locked).
 */
@Mod.EventBusSubscriber(modid = DoomSG.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EffectEvents {

    /** Amplify final damage taken. */
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        MobEffectInstance eff = event.getEntity().getEffect(ModEffects.VULNERABILITY.get());
        if (eff != null) {
            float mult = 1.0F + Config.VULN_PER_LEVEL.get().floatValue() * (eff.getAmplifier() + 1);
            event.setAmount(event.getAmount() * mult);
        }
    }

    /** Action lock: zero out movement and AI every tick while affected. */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide) return;
        if (!e.hasEffect(ModEffects.VULNERABILITY.get())) return;

        Vec3 dm = e.getDeltaMovement();
        e.setDeltaMovement(0.0D, dm.y, 0.0D);
        e.xxa = 0.0F;
        e.yya = 0.0F;
        e.zza = 0.0F;
        e.setJumping(false);
        e.hurtMarked = true;
        if (e instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setTarget(null);
        }
        ensureGlow(e); // vulnerable mobs glow blue
    }

    /** A stunned attacker deals no damage. */
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        Entity src = event.getSource().getEntity();
        if (src instanceof LivingEntity le && le.hasEffect(ModEffects.VULNERABILITY.get())) {
            event.setCanceled(true);
        }
    }

    // ---- blue glow while Vulnerable (synced glowing flag + a blue scoreboard team for the outline) ----

    private static final String TEAM_NAME = "doom_sg_vuln";

    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        MobEffectInstance inst = event.getEffectInstance();
        if (inst != null && inst.getEffect() == ModEffects.VULNERABILITY.get()) clearGlow(event.getEntity());
    }

    @SubscribeEvent
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        if (event.getEffect() == ModEffects.VULNERABILITY.get()) clearGlow(event.getEntity());
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        clearGlow(event.getEntity());
    }

    private static void ensureGlow(LivingEntity e) {
        if (!(e.level() instanceof ServerLevel sl)) return;
        e.setGlowingTag(true);
        PlayerTeam team = vulnTeam(sl);
        if (e.getTeam() != team) {
            sl.getScoreboard().addPlayerToTeam(e.getScoreboardName(), team);
        }
    }

    private static void clearGlow(LivingEntity e) {
        if (!(e.level() instanceof ServerLevel sl)) return;
        e.setGlowingTag(false);
        PlayerTeam current = sl.getScoreboard().getPlayersTeam(e.getScoreboardName());
        if (current != null && TEAM_NAME.equals(current.getName())) {
            sl.getScoreboard().removePlayerFromTeam(e.getScoreboardName(), current);
        }
    }

    private static PlayerTeam vulnTeam(ServerLevel sl) {
        Scoreboard sb = sl.getScoreboard();
        PlayerTeam t = sb.getPlayerTeam(TEAM_NAME);
        if (t == null) {
            t = sb.addPlayerTeam(TEAM_NAME);
            t.setColor(ChatFormatting.BLUE);
            t.setSeeFriendlyInvisibles(false);
        }
        return t;
    }

    private EffectEvents() {}
}
