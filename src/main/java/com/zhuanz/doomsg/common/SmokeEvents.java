package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.DoomSG;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Smoke bomb targeting logic: a non-player mob cannot acquire or keep a PLAYER target when that
 * player is inside an active smoke cloud, or when the mob's line of sight to the player passes
 * through one. Clouds are tracked per-dimension in a server-side, time-stamped list (the visual is
 * a separate {@link com.zhuanz.doomsg.entity.SmokeCloudEntity}). Only affects mobs, never PvP.
 *
 * <p>The {@code CLOUDS} list is server-main-thread state (only mutated from {@code deploySmoke} and
 * the server tick). It is in-memory only; {@code SmokeCloudEntity} is intentionally not persisted
 * ({@code shouldBeSaved()=false}) so the visual and the targeting state expire together on restart.
 */
@Mod.EventBusSubscriber(modid = DoomSG.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SmokeEvents {

    private record Cloud(ResourceKey<Level> dim, Vec3 center, double radius, long expireAt) {}

    private static final List<Cloud> CLOUDS = new ArrayList<>();

    /** Register a new cloud (server-main-thread only, from deploySmoke). */
    public static void add(ResourceKey<Level> dim, Vec3 center, double radius, long expireAt) {
        CLOUDS.add(new Cloud(dim, center, radius, expireAt));
    }

    /** Expire clouds once per server tick, comparing each against its OWN dimension's game time. */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || CLOUDS.isEmpty()) return;
        MinecraftServer server = event.getServer();
        CLOUDS.removeIf(c -> {
            ServerLevel lvl = server.getLevel(c.dim);
            return lvl == null || lvl.getGameTime() >= c.expireAt;
        });
    }

    /** True if a mob in {@code dim} should not see {@code player} (player inside, or LOS through smoke). */
    private static boolean hidden(ResourceKey<Level> dim, Mob mob, Player player) {
        Vec3 pe = player.getEyePosition();
        Vec3 pf = player.position();
        Vec3 me = mob.getEyePosition();
        for (Cloud c : CLOUDS) {
            if (!c.dim.equals(dim)) continue;
            double r2 = c.radius * c.radius;
            if (pe.distanceToSqr(c.center) <= r2 || pf.distanceToSqr(c.center) <= r2) return true;
            if (segmentIntersectsSphere(me, pe, c.center, c.radius)) return true;
        }
        return false;
    }

    /** Closest-point-on-segment vs sphere-center distance test. */
    private static boolean segmentIntersectsSphere(Vec3 a, Vec3 b, Vec3 center, double r) {
        Vec3 d = b.subtract(a);
        double dd = d.dot(d);
        if (dd < 1.0E-8D) return a.distanceToSqr(center) <= r * r;
        double t = Math.max(0.0D, Math.min(1.0D, -a.subtract(center).dot(d) / dd));
        return a.add(d.scale(t)).distanceToSqr(center) <= r * r;
    }

    /** Block a mob from acquiring a smoke-hidden player as its target. */
    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (!Config.MOD_ENABLED.get() || CLOUDS.isEmpty()) return;
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide) return;
        if (!(event.getNewTarget() instanceof Player player)) return;
        if (hidden(mob.level().dimension(), mob, player)) event.setCanceled(true);
    }

    /** Drop any already-locked target that is now smoke-hidden. */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (CLOUDS.isEmpty()) return;
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide) return;
        if (mob.getTarget() instanceof Player p && hidden(mob.level().dimension(), mob, p)) {
            mob.setTarget(null);
        }
    }

    private SmokeEvents() {}
}
