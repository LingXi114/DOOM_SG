package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.Config;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * The shoulder cannon's upgrade state, stored in the cannon ItemStack NBT:
 * <ul>
 *   <li>{@code Tier} – current tier (0 .. tierCap).</li>
 *   <li>{@code Stars} – nether stars consumed; each raises the tier cap by {@code capStepPerStar}.</li>
 *   <li>{@code AmmoBoost} – the one-time +1 global ammo reserve.</li>
 * </ul>
 *
 * <p>Each tier multiplies final DOOM SG damage by {@code (1 + damagePerTier)} (compounding).
 * Tier perks: +1 Vulnerability level / 5 tiers, +1s ice debuff / 10 tiers, +1 block range /
 * 10 tiers, -10% global cooldown / 5 tiers. The 4th config slot unlocks at the current cap.
 *
 * <p>All tunables (max tier, damage per tier, upgrade items, use limits) are read from {@link Config}.
 */
public final class CannonTier {

    public static final String TIER_KEY = "Tier";
    public static final String STARS_KEY = "Stars";
    public static final String AMMO_KEY = "AmmoBoost";
    public static final String FLAME_BURN_KEY = "FlameBurn";
    public static final String DRAGON_UP_KEY = "DragonUp";
    public static final String STAR_CDR_KEY = "StarCdr";
    public static final String STAR_BARRAGE_KEY = "StarBarrage";
    public static final String BH_UP_KEY = "BhUpgrade";

    public static final int BASE_SLOTS = 3;
    public static final int MAX_SLOTS = 4;

    private static final int VULN_PER_TIERS = 5;
    private static final int DEBUFF_SEC_PER_TIERS = 10;
    private static final int RANGE_PER_TIERS = 10;
    private static final int CDR_PER_TIERS = 5;
    private static final double CDR_STEP = 0.10D;
    public static final double MIN_CD_FACTOR = 0.10D;

    // --- config-backed limits ---
    public static int maxBaseTier() { return Config.BASE_MAX_TIER.get(); }
    public static int diamondLimit() { return Config.DIAMOND_TIER_LIMIT.get(); }
    public static int netheriteStep() { return Config.NETHERITE_STEP.get(); }
    public static int capStep() { return Config.CAP_STEP_PER_STAR.get(); }
    public static int maxStars() { return Config.MAX_STARS.get(); }
    public static int absoluteMaxTier() { return maxBaseTier() + capStep() * maxStars(); }

    // --- NBT state ---
    public static int getTier(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) return 0;
        return Mth.clamp(stack.getTag().getInt(TIER_KEY), 0, absoluteMaxTier());
    }

    public static void setTier(ItemStack stack, int tier) {
        stack.getOrCreateTag().putInt(TIER_KEY, Mth.clamp(tier, 0, absoluteMaxTier()));
    }

    public static int getStars(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) return 0;
        return Mth.clamp(stack.getTag().getInt(STARS_KEY), 0, maxStars());
    }

    public static void setStars(ItemStack stack, int stars) {
        stack.getOrCreateTag().putInt(STARS_KEY, Mth.clamp(stars, 0, maxStars()));
    }

    public static boolean hasAmmoBoost(ItemStack stack) {
        return stack != null && stack.hasTag() && stack.getTag().getBoolean(AMMO_KEY);
    }

    public static void setAmmoBoost(ItemStack stack, boolean on) {
        stack.getOrCreateTag().putBoolean(AMMO_KEY, on);
    }

    // --- flamethrower burn-time upgrade (blaze rod) ---
    public static int maxFlameBurnUpgrades() { return Config.FLAME_BURN_MAX.get(); }

    public static int getFlameBurnBonus(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) return 0;
        return Mth.clamp(stack.getTag().getInt(FLAME_BURN_KEY), 0, maxFlameBurnUpgrades());
    }

    public static void setFlameBurnBonus(ItemStack stack, int v) {
        stack.getOrCreateTag().putInt(FLAME_BURN_KEY, Mth.clamp(v, 0, maxFlameBurnUpgrades()));
    }

    public static boolean canUpgradeBurn(ItemStack stack) {
        return getFlameBurnBonus(stack) < maxFlameBurnUpgrades();
    }

    /** Total flamethrower burn seconds: base config + blaze-rod upgrades. */
    public static int flameBurnSeconds(ItemStack cannon) {
        return Config.FLAME_BURN_SECONDS.get() + getFlameBurnBonus(cannon);
    }

    // --- dragon's-breath damage upgrade (end crystal) ---
    public static int maxDragonUpgrades() { return Config.DRAGON_UP_MAX.get(); }

    public static int getDragonUpgrades(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) return 0;
        return Mth.clamp(stack.getTag().getInt(DRAGON_UP_KEY), 0, maxDragonUpgrades());
    }

    public static void setDragonUpgrades(ItemStack stack, int v) {
        stack.getOrCreateTag().putInt(DRAGON_UP_KEY, Mth.clamp(v, 0, maxDragonUpgrades()));
    }

    /** Dragon DoT multiplier from end-crystal upgrades (1.0 + amount * count). */
    public static double dragonDamageMult(ItemStack stack) {
        return 1.0D + Config.DRAGON_UP_AMOUNT.get() * getDragonUpgrades(stack);
    }

    /** End-crystal upgrade gating: 1st at dragonUpgradeTier1, 2nd at dragonUpgradeTier2. */
    public static boolean canUpgradeDragon(ItemStack stack) {
        int up = getDragonUpgrades(stack);
        if (up >= maxDragonUpgrades()) return false;
        int need = (up == 0) ? Config.DRAGON_UP_TIER1.get() : Config.DRAGON_UP_TIER2.get();
        return getTier(stack) >= need;
    }

    // --- Nether Star upgrades ---
    public static final double STAR_CDR_STEP = 0.10D;           // beacon: one-time -10% star cooldown
    private static final int STAR_RADIUS_PER_TIERS = 10;        // +0.5 explosion radius per 10 tiers
    private static final int STAR_DAMAGE_PER_TIERS = 10;        // +10% star damage per 10 tiers
    private static final double STAR_DAMAGE_STEP = 0.10D;

    public static boolean hasStarCdr(ItemStack stack) {
        return stack != null && stack.hasTag() && stack.getTag().getBoolean(STAR_CDR_KEY);
    }

    public static void setStarCdr(ItemStack stack, boolean on) {
        stack.getOrCreateTag().putBoolean(STAR_CDR_KEY, on);
    }

    public static boolean canUpgradeStarCdr(ItemStack stack) {
        return !hasStarCdr(stack);
    }

    public static int maxStarBarrage() { return Config.STAR_BARRAGE_MAX.get(); }

    public static int getStarBarrage(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) return 0;
        return Mth.clamp(stack.getTag().getInt(STAR_BARRAGE_KEY), 0, maxStarBarrage());
    }

    public static void setStarBarrage(ItemStack stack, int v) {
        stack.getOrCreateTag().putInt(STAR_BARRAGE_KEY, Mth.clamp(v, 0, maxStarBarrage()));
    }

    public static boolean canUpgradeStarBarrage(ItemStack stack) {
        return getStarBarrage(stack) < maxStarBarrage();
    }

    /** Total skulls per barrage: base config + wither-skull upgrades. */
    public static int starBarrageCount(ItemStack cannon) {
        return Config.STAR_COUNT.get() + getStarBarrage(cannon);
    }

    /** +0.5 explosion radius per 10 tiers. */
    public static double starRadiusBonus(int tier) {
        return 0.5D * (Math.max(0, tier) / STAR_RADIUS_PER_TIERS);
    }

    /** +10% star damage per 10 tiers (linear, on top of the compounding multiplier). */
    public static double starDamageMult(int tier) {
        return 1.0D + STAR_DAMAGE_STEP * (Math.max(0, tier) / STAR_DAMAGE_PER_TIERS);
    }

    // --- Black hole upgrades (disc fragments): each level -5% cooldown; the last level adds a finisher ---
    private static final double BH_CDR_PER_LEVEL = 0.05D;

    public static int maxBhUpgrade() { return Config.BH_UPGRADE_MAX.get(); }

    public static int getBhUpgrade(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) return 0;
        return Mth.clamp(stack.getTag().getInt(BH_UP_KEY), 0, maxBhUpgrade());
    }

    public static void setBhUpgrade(ItemStack stack, int v) {
        stack.getOrCreateTag().putInt(BH_UP_KEY, Mth.clamp(v, 0, maxBhUpgrade()));
    }

    public static boolean canUpgradeBh(ItemStack stack) {
        return getBhUpgrade(stack) < maxBhUpgrade();
    }

    /** Black-hole cooldown factor from disc-fragment upgrades: 1 - 0.05 per level (floored at 10%). */
    public static double bhCooldownFactor(ItemStack cannon) {
        return Math.max(MIN_CD_FACTOR, 1.0D - BH_CDR_PER_LEVEL * getBhUpgrade(cannon));
    }

    /** The black hole gains the finisher explosion once it reaches the max upgrade level. */
    public static boolean hasBhFinisher(ItemStack cannon) {
        return getBhUpgrade(cannon) >= maxBhUpgrade();
    }

    // --- armor-shard drop scaling (flamethrower) ---
    /** Armor shards a burning, flame-hit creature drops each second: base + tier/step. */
    public static int armorPerSecond(int tier) {
        int step = Math.max(1, Config.ARMOR_DROP_TIER_STEP.get());
        return Config.ARMOR_DROP_PER_SEC.get() + Math.max(0, tier) / step;
    }

    /** Armor shards dropped when a flame-burning creature is killed: base * (1 + tier/step). */
    public static int armorOnKill(int tier) {
        int step = Math.max(1, Config.ARMOR_DROP_TIER_STEP.get());
        return Config.ARMOR_DROP_ON_KILL.get() * (1 + Math.max(0, tier) / step);
    }

    /** Current tier ceiling for this cannon: baseMaxTier + capStep * stars. */
    public static int tierCap(ItemStack stack) {
        return Math.min(absoluteMaxTier(), maxBaseTier() + capStep() * getStars(stack));
    }

    // --- damage ---
    public static double multiplier(int tier) {
        return Math.pow(1.0D + Config.DAMAGE_PER_TIER.get(), Math.max(0, tier));
    }

    public static double multiplier(ItemStack cannon) {
        return multiplier(getTier(cannon));
    }

    public static double multiplierForWorn(Player player) {
        return CuriosIntegration.getShoulderCannon(player).map(CannonTier::multiplier).orElse(1.0D);
    }

    // --- tier perks ---
    /** Extra Vulnerability levels from the ice bomb: +1 per 5 tiers. */
    public static int vulnerabilityBonus(int tier) {
        return Math.max(0, tier) / VULN_PER_TIERS;
    }

    /** Extra ice-debuff seconds: +1 per 10 tiers. */
    public static int debuffBonusSeconds(int tier) {
        return Math.max(0, tier) / DEBUFF_SEC_PER_TIERS;
    }

    /** Extra effect radius/range in blocks for every ability: +1 per 10 tiers. */
    public static int rangeBonus(int tier) {
        return Math.max(0, tier) / RANGE_PER_TIERS;
    }

    /** Global cooldown factor: 1 - 0.1 per 5 tiers (additive, floored). */
    public static double cooldownFactor(int tier) {
        return Math.max(MIN_CD_FACTOR, 1.0D - CDR_STEP * (Math.max(0, tier) / CDR_PER_TIERS));
    }

    public static double cooldownFactorForWorn(Player player) {
        return CuriosIntegration.getShoulderCannon(player).map(c -> cooldownFactor(getTier(c))).orElse(1.0D);
    }

    /** +1 ammo reserve if the worn cannon has the one-time ammo boost. */
    public static int ammoBonusForWorn(Player player) {
        return CuriosIntegration.getShoulderCannon(player).map(c -> hasAmmoBoost(c) ? 1 : 0).orElse(0);
    }

    // --- upgrade gating ---
    public static boolean canUpgradeWithDiamond(int tier) {
        return tier >= 0 && tier < diamondLimit();
    }

    public static boolean canUpgradeWithNetherite(ItemStack cannon) {
        int tier = getTier(cannon);
        return tier >= diamondLimit() && tier < tierCap(cannon);
    }

    public static boolean canRaiseCap(ItemStack cannon) {
        return getStars(cannon) < maxStars();
    }

    public static boolean canAmmoBoost(ItemStack cannon) {
        return getTier(cannon) >= maxBaseTier() && !hasAmmoBoost(cannon);
    }

    /** True once the cannon reaches its current tier cap. */
    public static boolean isMaxed(ItemStack cannon) {
        return getTier(cannon) >= tierCap(cannon);
    }

    /** Config slots exposed: 4 once the cannon is at its current cap, otherwise 3. */
    public static int slotCount(ItemStack cannon) {
        return isMaxed(cannon) ? MAX_SLOTS : BASE_SLOTS;
    }

    private CannonTier() {}
}
