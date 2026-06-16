package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.network.ChargePacket;
import com.zhuanz.doomsg.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

/**
 * Per-player charge/ammo system, computed lazily (no per-tick work): each ability holds up
 * to maxCharges and regains one charge every rechargeTicks. Indexed by Abilities.Type ordinal.
 */
public final class Charges {

    public static final int COUNT = 9;
    private static final String ROOT = "doom_sg_charges";

    public static int maxOf(int a) {
        return switch (a) {
            case 0 -> Config.FRAG_MAX.get();
            case 1 -> Config.ICE_MAX.get();
            case 2 -> Config.FLAME_MAX.get();
            case 3 -> Config.ENDER_MAX.get();
            case 5 -> Config.DRAGON_MAX.get();
            case 6 -> Config.STAR_MAX.get();
            case 7 -> Config.SMOKE_MAX.get();
            case 8 -> Config.BH_MAX.get();
            case 4 -> Config.BP_MAX.get();
            default -> throw new IllegalArgumentException("unknown ability ordinal: " + a);
        };
    }

    public static int rechargeOf(int a) {
        return Math.max(1, switch (a) {
            case 0 -> Config.FRAG_RECHARGE.get();
            case 1 -> Config.ICE_RECHARGE.get();
            case 2 -> Config.FLAME_RECHARGE.get();
            case 3 -> Config.ENDER_RECHARGE.get();
            case 5 -> Config.DRAGON_RECHARGE.get();
            case 6 -> Config.STAR_RECHARGE.get();
            case 7 -> Config.SMOKE_RECHARGE.get();
            case 8 -> Config.BH_RECHARGE.get();
            case 4 -> Config.BP_RECHARGE.get();
            default -> throw new IllegalArgumentException("unknown ability ordinal: " + a);
        });
    }

    /** Base recharge reduced by the worn cannon's global-cooldown factor (-10% per 5 tiers), plus the
     *  Nether Star's beacon CDR upgrade (-10% of base) when applicable. */
    public static int effectiveRecharge(Player p, int a) {
        double factor = CannonTier.cooldownFactorForWorn(p);
        if (a == Abilities.Type.WITHER_STAR.ordinal()
                && CuriosIntegration.getShoulderCannon(p).map(CannonTier::hasStarCdr).orElse(false)) {
            factor *= (1.0D - CannonTier.STAR_CDR_STEP);
        }
        if (a == Abilities.Type.BLACK_HOLE.ordinal()) {
            factor *= CuriosIntegration.getShoulderCannon(p).map(CannonTier::bhCooldownFactor).orElse(1.0D);
        }
        factor = Math.max(CannonTier.MIN_CD_FACTOR, factor); // floor the COMBINED reduction at 10%
        return Math.max(1, (int) Math.round(rechargeOf(a) * factor));
    }

    /** Base max charges plus +1 if the worn cannon has the one-time ammo-reserve boost. */
    public static int effectiveMax(Player p, int a) {
        return maxOf(a) + CannonTier.ammoBonusForWorn(p);
    }

    private static CompoundTag data(Player p) {
        CompoundTag pd = p.getPersistentData();
        if (!pd.contains(ROOT)) pd.put(ROOT, new CompoundTag());
        return pd.getCompound(ROOT);
    }

    /** Current charges for ability a; advances and persists the lazy counter. */
    public static int current(Player p, int a) {
        CompoundTag t = data(p);
        long now = p.level().getGameTime();
        int max = effectiveMax(p, a);
        String ck = "c" + a, tk = "t" + a, ik = "i" + a;

        if (!t.getBoolean(ik)) {           // first time seen: start full
            t.putInt(ck, max);
            t.putLong(tk, now);
            t.putBoolean(ik, true);
        }
        int c = t.getInt(ck);
        if (c >= max) {
            t.putInt(ck, max);
            t.putLong(tk, now);
            return max;
        }
        long snap = t.getLong(tk);
        int rech = effectiveRecharge(p, a);
        long elapsed = now - snap;
        if (elapsed >= rech) {
            int gained = (int) (elapsed / rech);
            c = Math.min(max, c + gained);
            snap = (c >= max) ? now : snap + (long) gained * rech;
            t.putInt(ck, c);
            t.putLong(tk, snap);
        }
        return c;
    }

    public static long snapshot(Player p, int a) {
        return data(p).getLong("t" + a);
    }

    /** Consume one charge if available. */
    public static boolean tryUse(ServerPlayer p, int a) {
        int c = current(p, a);
        if (c <= 0) return false;
        CompoundTag t = data(p);
        if (c >= effectiveMax(p, a)) {     // was full: start the recharge clock now
            t.putLong("t" + a, p.level().getGameTime());
        }
        t.putInt("c" + a, c - 1);
        sync(p);
        return true;
    }

    public static void sync(ServerPlayer p) {
        int[] c = new int[COUNT];
        long[] snap = new long[COUNT];
        int[] max = new int[COUNT];
        int[] rech = new int[COUNT];
        for (int a = 0; a < COUNT; a++) {
            c[a] = current(p, a);
            snap[a] = snapshot(p, a);
            max[a] = effectiveMax(p, a);
            rech[a] = effectiveRecharge(p, a);
        }
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ChargePacket(c, snap, max, rech));
    }

    public static void copy(Player from, Player to) {
        CompoundTag s = from.getPersistentData().getCompound(ROOT);
        to.getPersistentData().put(ROOT, s.copy());
    }

    private Charges() {}
}
