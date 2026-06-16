package com.zhuanz.doomsg.client;

import com.zhuanz.doomsg.common.Abilities;
import com.zhuanz.doomsg.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;

/** Client mirror of the charge system; computes charges/recharge progress lazily for the HUD. */
public final class ClientCharges {

    private static final int N = 9;
    private static final int[] charges = new int[N];
    private static final long[] snapshot = new long[N];
    private static final int[] max = new int[N];
    private static final int[] recharge = new int[N];
    private static final int[] lastShown = new int[N];

    private static long now() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null ? mc.level.getGameTime() : 0L;
    }

    public static void set(int[] c, long[] s, int[] mx, int[] r) {
        for (int a = 0; a < N && a < c.length; a++) {
            charges[a] = c[a];
            snapshot[a] = s[a];
            max[a] = mx[a];
            recharge[a] = r[a];
            lastShown[a] = currentCharges(a);   // avoid a spurious ding right after a sync
        }
    }

    public static int currentCharges(int a) {
        if (a < 0 || a >= N || max[a] <= 0) return 0;
        if (charges[a] >= max[a]) return max[a];
        int r = Math.max(1, recharge[a]);
        long el = now() - snapshot[a];
        if (el < 0) el = 0;
        return Math.min(max[a], charges[a] + (int) (el / r));
    }

    public static int maxOf(int a) {
        return (a >= 0 && a < N) ? max[a] : 0;
    }

    /** 0..1 progress of the next charge (1 = full). */
    public static float progress(int a) {
        if (a < 0 || a >= N) return 1.0F;
        if (currentCharges(a) >= max[a]) return 1.0F;
        int r = Math.max(1, recharge[a]);
        long el = now() - snapshot[a];
        if (el < 0) el = 0;
        return (el % r) / (float) r;
    }

    /** Called each client tick: ding the moment a charge finishes recharging. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        for (int a = 0; a < N; a++) {
            int cur = currentCharges(a);
            if (cur > lastShown[a]) {
                SoundEvent snd = (a == Abilities.Type.BLOOD_PUNCH.ordinal())
                    ? ModSounds.BLOODPUNCH_READY.get() : ModSounds.RELOAD_COMPLETE.get();
                float pitch = 0.85F + mc.player.getRandom().nextFloat() * 0.3F; // random reload pitch [0.85, 1.15)
                mc.player.playSound(snd, 0.7F, pitch);
            }
            lastShown[a] = cur;
        }
    }

    private ClientCharges() {}
}
