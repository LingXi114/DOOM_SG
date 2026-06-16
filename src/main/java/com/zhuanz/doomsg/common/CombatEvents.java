package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.entity.DoomOrbEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Combat hooks for the new mechanics:
 * <ul>
 *   <li>Custom Armor soaks player damage before health (void / {@code /kill} still bypass it).</li>
 *   <li>A flame-hit, burning creature sheds armor shards every second, and a big burst when killed
 *       while still burning.</li>
 * </ul>
 * Life containers (Blood Punch) are dropped directly from the ability, where the kill is attributable.
 */
@Mod.EventBusSubscriber(modid = DoomSG.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CombatEvents {

    /** Tag the flamethrower writes onto a hit creature so we know it (and its tier) can shed shards. */
    public static final String FLAMED_TAG = "doom_sg_flamed";
    public static final String FLAME_TIER_TAG = "doom_sg_flame_tier";

    private static final int MAX_ORBS_PER_DROP = 8;

    /** Custom armor absorbs incoming player damage before it reaches health. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onPlayerHurt(LivingHurtEvent event) {
        if (!Config.MOD_ENABLED.get()) return;
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return; // void / /kill

        float armor = DoomArmor.get(p);
        if (armor <= 0f) return;
        float amount = event.getAmount();
        if (amount <= 0f) return;

        float absorbed = Math.min(armor, amount);
        event.setAmount(amount - absorbed);
        DoomArmor.set(p, armor - absorbed);
    }

    /**
     * Burning, flame-hit creatures shed armor shards once per second. We gate on "is on fire" BEFORE
     * touching persistent data, so the vast majority of (non-burning) mobs never allocate an NBT tag.
     * Both drop paths require the creature to still be on fire, so a stale tag can never mis-fire.
     */
    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e instanceof Player) return;
        Level level = e.level();
        if (level.isClientSide) return;
        if (e.getRemainingFireTicks() <= 0 || e.tickCount % 20 != 0) return; // cheap gate, no NBT yet

        CompoundTag pd = e.getPersistentData();
        if (!pd.getBoolean(FLAMED_TAG)) return;

        int n = CannonTier.armorPerSecond(pd.getInt(FLAME_TIER_TAG));
        DoomOrbEntity.spawn(level, e.getX(), e.getY() + e.getBbHeight() * 0.5D, e.getZ(),
            DoomOrbEntity.TYPE_ARMOR, n, MAX_ORBS_PER_DROP);
    }

    /** A flame-hit creature killed while still burning drops a big armor-shard burst. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide || e instanceof Player) return;
        if (e.getRemainingFireTicks() <= 0) return;          // must still be burning

        CompoundTag pd = e.getPersistentData();
        if (!pd.getBoolean(FLAMED_TAG)) return;

        int n = CannonTier.armorOnKill(pd.getInt(FLAME_TIER_TAG));
        DoomOrbEntity.spawn(e.level(), e.getX(), e.getY() + e.getBbHeight() * 0.5D, e.getZ(),
            DoomOrbEntity.TYPE_ARMOR, n, MAX_ORBS_PER_DROP);
    }

    private CombatEvents() {}
}
