package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.network.ArmorPacket;
import com.zhuanz.doomsg.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

/**
 * The player's custom "Armor" — a damage buffer that is entirely separate from vanilla armor
 * points and absorption hearts. Each collected armor shard adds 1; armor soaks incoming damage
 * before health and is capped at {@code capFraction * maxHealth}. Stored in the player's
 * persistent data and intentionally NOT carried across death (it resets on respawn).
 */
public final class DoomArmor {

    private static final String KEY = "doom_sg_armor";

    public static float maxArmor(Player p) {
        return (float) (p.getMaxHealth() * Config.ARMOR_CAP_FRACTION.get());
    }

    public static float get(Player p) {
        CompoundTag pd = p.getPersistentData();
        return pd.contains(KEY) ? Math.max(0f, pd.getFloat(KEY)) : 0f;
    }

    /** Set the armor value (clamped to [0, cap], rounded to 2 decimals) and sync to the owning client. */
    public static void set(Player p, float v) {
        float clamped = Math.max(0f, Math.min(v, maxArmor(p)));
        clamped = Math.round(clamped * 100.0f) / 100.0f; // 2-decimal precision
        p.getPersistentData().putFloat(KEY, clamped);
        if (p instanceof ServerPlayer sp) sync(sp);
    }

    /** Add armor (capped, 2-decimal). Returns how much was actually stored; excess is discarded. */
    public static float add(Player p, float amount) {
        float before = get(p);
        set(p, before + amount);
        return get(p) - before;
    }

    public static void sync(ServerPlayer p) {
        if (ModNetwork.CHANNEL == null) return;
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ArmorPacket(get(p), maxArmor(p)));
    }

    private DoomArmor() {}
}
