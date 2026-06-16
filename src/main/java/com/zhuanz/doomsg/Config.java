package com.zhuanz.doomsg;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Gameplay config (COMMON, synced to clients). Every ability now has a charge/ammo
 * system: it can hold up to maxCharges, and recharges one charge every rechargeTicks.
 */
public final class Config {

    public static final ForgeConfigSpec SPEC;

    // General
    public static final ForgeConfigSpec.BooleanValue MOD_ENABLED;
    public static final ForgeConfigSpec.BooleanValue CONSUME_AMMO;
    public static final ForgeConfigSpec.BooleanValue PVP_ENABLED;

    // Med Syringe
    public static final ForgeConfigSpec.IntValue SYRINGE_COOLDOWN;
    public static final ForgeConfigSpec.DoubleValue SYRINGE_HEAL_PER_LEVEL;
    public static final ForgeConfigSpec.DoubleValue SYRINGE_AOE_RADIUS;
    public static final ForgeConfigSpec.IntValue SYRINGE_MAX_STACK;

    // Upgrade / tier system
    public static final ForgeConfigSpec.IntValue BASE_MAX_TIER;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_PER_TIER;
    public static final ForgeConfigSpec.IntValue DIAMOND_TIER_LIMIT;
    public static final ForgeConfigSpec.IntValue NETHERITE_STEP;
    public static final ForgeConfigSpec.IntValue CAP_STEP_PER_STAR;
    public static final ForgeConfigSpec.IntValue MAX_STARS;
    public static final ForgeConfigSpec.ConfigValue<String> DIAMOND_ITEM;
    public static final ForgeConfigSpec.ConfigValue<String> NETHERITE_ITEM;
    public static final ForgeConfigSpec.ConfigValue<String> CAP_ITEM;
    public static final ForgeConfigSpec.ConfigValue<String> AMMO_TEMPLATE_ITEM;
    public static final ForgeConfigSpec.ConfigValue<String> AMMO_ITEM;
    public static final ForgeConfigSpec.IntValue FLAME_BURN_MAX;
    public static final ForgeConfigSpec.ConfigValue<String> FLAME_UPGRADE_ITEM;
    public static final ForgeConfigSpec.IntValue DRAGON_UP_MAX;
    public static final ForgeConfigSpec.DoubleValue DRAGON_UP_AMOUNT;
    public static final ForgeConfigSpec.IntValue DRAGON_UP_TIER1;
    public static final ForgeConfigSpec.IntValue DRAGON_UP_TIER2;
    public static final ForgeConfigSpec.ConfigValue<String> DRAGON_UPGRADE_ITEM;

    // Armor / damage-absorption (the flamethrower's armor shards)
    public static final ForgeConfigSpec.DoubleValue ARMOR_CAP_FRACTION;
    public static final ForgeConfigSpec.DoubleValue ARMOR_PER_SHARD_FRACTION;
    public static final ForgeConfigSpec.IntValue ARMOR_DROP_PER_SEC;
    public static final ForgeConfigSpec.IntValue ARMOR_DROP_ON_KILL;
    public static final ForgeConfigSpec.IntValue ARMOR_DROP_TIER_STEP;

    // Life containers (blood-punch kills)
    public static final ForgeConfigSpec.DoubleValue LIFE_HEAL_FRACTION;
    public static final ForgeConfigSpec.IntValue LIFE_DROP_MIN;
    public static final ForgeConfigSpec.IntValue LIFE_DROP_MAX;

    // Shared pickup-orb behavior
    public static final ForgeConfigSpec.DoubleValue ORB_PICKUP_RANGE;
    public static final ForgeConfigSpec.IntValue ORB_LIFESPAN_SECONDS;

    // Dragon cloud debuffs
    public static final ForgeConfigSpec.IntValue DRAGON_SLOW_LEVEL;
    public static final ForgeConfigSpec.IntValue DRAGON_WITHER_LEVEL;

    // Integration: Fungal Infection: Spore
    public static final ForgeConfigSpec.ConfigValue<String> SPORE_MOD_ID;
    public static final ForgeConfigSpec.DoubleValue SPORE_DURATION_MULT;
    public static final ForgeConfigSpec.DoubleValue SPORE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue SPORE_DAMAGE_SCALE;

    // Frag grenade
    public static final ForgeConfigSpec.IntValue FRAG_MAX;
    public static final ForgeConfigSpec.IntValue FRAG_RECHARGE;
    public static final ForgeConfigSpec.DoubleValue FRAG_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue FRAG_ATK_SCALE;
    public static final ForgeConfigSpec.DoubleValue FRAG_RADIUS;
    public static final ForgeConfigSpec.DoubleValue FRAG_SPEED;

    // Ice bomb (no damage; applies debuffs)
    public static final ForgeConfigSpec.IntValue ICE_MAX;
    public static final ForgeConfigSpec.IntValue ICE_RECHARGE;
    public static final ForgeConfigSpec.IntValue ICE_DEBUFF_SECONDS;
    public static final ForgeConfigSpec.DoubleValue ICE_RADIUS;
    public static final ForgeConfigSpec.DoubleValue ICE_SPEED;

    // Flame belch
    public static final ForgeConfigSpec.IntValue FLAME_MAX;
    public static final ForgeConfigSpec.IntValue FLAME_RECHARGE;
    public static final ForgeConfigSpec.IntValue FLAME_BURN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FLAME_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue FLAME_RANGE;

    // Ender pearl (teleport + impact burst)
    public static final ForgeConfigSpec.IntValue ENDER_MAX;
    public static final ForgeConfigSpec.IntValue ENDER_RECHARGE;
    public static final ForgeConfigSpec.DoubleValue ENDER_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue ENDER_ATK_SCALE;
    public static final ForgeConfigSpec.DoubleValue ENDER_RADIUS;
    public static final ForgeConfigSpec.IntValue ENDER_INVULN_TICKS;

    // Dragon's breath (thrown -> lingering DoT cloud)
    public static final ForgeConfigSpec.IntValue DRAGON_MAX;
    public static final ForgeConfigSpec.IntValue DRAGON_RECHARGE;
    public static final ForgeConfigSpec.DoubleValue DRAGON_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DRAGON_ATK_SCALE;
    public static final ForgeConfigSpec.DoubleValue DRAGON_RADIUS;
    public static final ForgeConfigSpec.IntValue DRAGON_DURATION_SECONDS;
    public static final ForgeConfigSpec.IntValue DRAGON_TICK_INTERVAL;
    public static final ForgeConfigSpec.DoubleValue DRAGON_SPEED;

    // Blood punch
    public static final ForgeConfigSpec.IntValue BP_MAX;
    public static final ForgeConfigSpec.IntValue BP_RECHARGE;
    public static final ForgeConfigSpec.DoubleValue BP_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue BP_ATK_SCALE;
    public static final ForgeConfigSpec.DoubleValue BP_RADIUS;
    public static final ForgeConfigSpec.DoubleValue BP_CONE_DEGREES;
    public static final ForgeConfigSpec.DoubleValue BP_KNOCKBACK;

    // Nether Star (wither-skull barrage)
    public static final ForgeConfigSpec.IntValue STAR_MAX;
    public static final ForgeConfigSpec.IntValue STAR_RECHARGE;
    public static final ForgeConfigSpec.DoubleValue STAR_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue STAR_ATK_SCALE;
    public static final ForgeConfigSpec.DoubleValue STAR_RADIUS;
    public static final ForgeConfigSpec.IntValue STAR_COUNT;
    public static final ForgeConfigSpec.DoubleValue STAR_SPEED;
    public static final ForgeConfigSpec.IntValue STAR_WITHER_LEVEL;
    public static final ForgeConfigSpec.IntValue STAR_WITHER_SECONDS;
    public static final ForgeConfigSpec.IntValue STAR_BARRAGE_MAX;
    public static final ForgeConfigSpec.ConfigValue<String> STAR_CDR_ITEM;
    public static final ForgeConfigSpec.ConfigValue<String> STAR_BARRAGE_ITEM;

    // Smoke bomb (mobs can't target players inside/behind the cloud)
    public static final ForgeConfigSpec.IntValue SMOKE_MAX;
    public static final ForgeConfigSpec.IntValue SMOKE_RECHARGE;
    public static final ForgeConfigSpec.DoubleValue SMOKE_RADIUS;
    public static final ForgeConfigSpec.IntValue SMOKE_DURATION;

    // Black hole (Echo Shard): a gravity well that pulls non-players to its center
    public static final ForgeConfigSpec.IntValue BH_MAX;
    public static final ForgeConfigSpec.IntValue BH_RECHARGE;
    public static final ForgeConfigSpec.DoubleValue BH_RADIUS;
    public static final ForgeConfigSpec.IntValue BH_DURATION;
    public static final ForgeConfigSpec.DoubleValue BH_PULL;
    public static final ForgeConfigSpec.DoubleValue BH_SPEED;
    public static final ForgeConfigSpec.IntValue BH_UPGRADE_MAX;
    public static final ForgeConfigSpec.ConfigValue<String> BH_UPGRADE_ITEM;
    public static final ForgeConfigSpec.DoubleValue BH_FINISHER_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue BH_FINISHER_ATK_SCALE;
    public static final ForgeConfigSpec.DoubleValue BH_FINISHER_RADIUS;

    // Maid integration (Touhou Little Maid wears the cannon and auto-fires)
    public static final ForgeConfigSpec.BooleanValue MAID_ENABLED;
    public static final ForgeConfigSpec.IntValue MAID_FIRE_INTERVAL;

    // Vulnerability effect
    public static final ForgeConfigSpec.DoubleValue VULN_PER_LEVEL;

    // Shared
    public static final ForgeConfigSpec.BooleanValue GRENADE_BREAKS_BLOCKS;

    // Particle colors (hex RGB)
    public static final ForgeConfigSpec.ConfigValue<String> FRAG_TRAIL_COLOR;
    public static final ForgeConfigSpec.ConfigValue<String> ICE_TRAIL_COLOR;
    public static final ForgeConfigSpec.ConfigValue<String> BP_SWEEP_COLOR1;
    public static final ForgeConfigSpec.ConfigValue<String> BP_SWEEP_COLOR2;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Master switch for the whole mod.").push("general");
        MOD_ENABLED = b.comment("Enable DOOM SG abilities and smithing-table upgrades. If false, keys do nothing and upgrades are disabled.").translation("doom_sg.config.general.enabled").define("enabled", true);
        CONSUME_AMMO = b.comment("If true, firing a cannon ability consumes 1 matching item from the player's inventory (Fire Charge/Blue Ice/Lava Bucket/Ender Pearl/Dragon's Breath). Creative players are exempt. Default off.").translation("doom_sg.config.general.consumeAmmo").define("consumeAmmo", false);
        PVP_ENABLED = b.comment("If true, this mod's HARMFUL effects may affect OTHER players (e.g. the syringe's splash/lingering AoE). Beneficial effects always apply. Default off (no friendly fire).").translation("doom_sg.config.general.pvpEnabled").define("pvpEnabled", false);
        b.pop();

        b.comment("Med Syringe: a Curios injector loaded with potions (up to 16 types, 5 bottles each).").push("syringe");
        SYRINGE_COOLDOWN = b.comment("Cooldown ticks after an injection (30 = 1.5s).").translation("doom_sg.config.syringe.cooldownTicks").defineInRange("cooldownTicks", 30, 0, 1_000_000);
        SYRINGE_HEAL_PER_LEVEL = b.comment("Instant Health heal per potion level, as a fraction of max health (0.25 = 25%/level).").translation("doom_sg.config.syringe.healPerLevel").defineInRange("instantHealPerLevel", 0.25D, 0.0D, 100.0D);
        SYRINGE_AOE_RADIUS = b.comment("Splash/Lingering injection radius in blocks (affects players only).").translation("doom_sg.config.syringe.aoeRadius").defineInRange("aoeRadius", 3.0D, 0.5D, 32.0D);
        SYRINGE_MAX_STACK = b.comment("Max bottles of the same potion stacked per syringe slot.").translation("doom_sg.config.syringe.maxStackPerType").defineInRange("maxStackPerType", 5, 1, 64);
        b.pop();

        b.comment("Shoulder cannon tier / upgrade system. Final damage = base * (1 + damagePerTier)^tier.").push("upgrade");
        BASE_MAX_TIER = b.comment("Base max tier before nether-star cap raises. Also the 'maxed' milestone for the 4th slot when no stars are used.").translation("doom_sg.config.upgrade.baseMaxTier").defineInRange("baseMaxTier", 20, 1, 1000);
        DAMAGE_PER_TIER = b.comment("Final-damage bonus per tier (0.10 = +10% per tier, compounding).").translation("doom_sg.config.upgrade.damagePerTier").defineInRange("damagePerTier", 0.10D, 0.0D, 100.0D);
        DIAMOND_TIER_LIMIT = b.comment("Diamond upgrades work only below this tier (= number of diamond uses).").translation("doom_sg.config.upgrade.diamondTierLimit").defineInRange("diamondTierLimit", 5, 1, 1000);
        NETHERITE_STEP = b.comment("Tiers gained per netherite-block upgrade.").translation("doom_sg.config.upgrade.netheriteStep").defineInRange("netheriteStep", 2, 1, 100);
        CAP_STEP_PER_STAR = b.comment("Tier-cap increase per cap item (nether star).").translation("doom_sg.config.upgrade.capStepPerStar").defineInRange("capStepPerStar", 2, 1, 100);
        MAX_STARS = b.comment("Max number of cap items (nether stars) usable. Cap = baseMaxTier + capStepPerStar * stars.").translation("doom_sg.config.upgrade.maxStars").defineInRange("maxStars", 5, 0, 100);
        DIAMOND_ITEM = b.comment("Item id used for the +1 tier upgrade.").translation("doom_sg.config.upgrade.diamondItem").define("diamondItem", "minecraft:diamond_block");
        NETHERITE_ITEM = b.comment("Item id used for the +netheriteStep tier upgrade.").translation("doom_sg.config.upgrade.netheriteItem").define("netheriteItem", "minecraft:netherite_block");
        CAP_ITEM = b.comment("Item id that raises the tier cap.").translation("doom_sg.config.upgrade.capItem").define("capItem", "minecraft:nether_star");
        AMMO_TEMPLATE_ITEM = b.comment("Template-slot item for the one-time +1 ammo-reserve upgrade.").translation("doom_sg.config.upgrade.ammoTemplateItem").define("ammoTemplateItem", "minecraft:netherite_upgrade_smithing_template");
        AMMO_ITEM = b.comment("Addition-slot item for the one-time +1 ammo-reserve upgrade.").translation("doom_sg.config.upgrade.ammoItem").define("ammoItem", "minecraft:ender_chest");
        FLAME_BURN_MAX = b.comment("Max blaze-rod burn-time upgrades (+1s of flamethrower burn each).").translation("doom_sg.config.upgrade.flameBurnMaxUpgrades").defineInRange("flameBurnMaxUpgrades", 3, 0, 100);
        FLAME_UPGRADE_ITEM = b.comment("Addition-slot item that adds +1s flamethrower burn time (empty template).").translation("doom_sg.config.upgrade.flameUpgradeItem").define("flameUpgradeItem", "minecraft:blaze_rod");
        DRAGON_UP_MAX = b.comment("Max end-crystal dragon-damage upgrades.").translation("doom_sg.config.upgrade.dragonUpgradeMax").defineInRange("dragonUpgradeMax", 2, 0, 100);
        DRAGON_UP_AMOUNT = b.comment("Dragon's-breath DoT bonus per end-crystal upgrade (0.20 = +20%).").translation("doom_sg.config.upgrade.dragonUpgradeAmount").defineInRange("dragonUpgradeAmount", 0.20D, 0.0D, 100.0D);
        DRAGON_UP_TIER1 = b.comment("Tier required for the 1st end-crystal dragon upgrade.").translation("doom_sg.config.upgrade.dragonUpgradeTier1").defineInRange("dragonUpgradeTier1", 20, 0, 1000);
        DRAGON_UP_TIER2 = b.comment("Tier required for the 2nd end-crystal dragon upgrade.").translation("doom_sg.config.upgrade.dragonUpgradeTier2").defineInRange("dragonUpgradeTier2", 30, 0, 1000);
        DRAGON_UPGRADE_ITEM = b.comment("Addition-slot item for the dragon-damage upgrade (empty template).").translation("doom_sg.config.upgrade.dragonUpgradeItem").define("dragonUpgradeItem", "minecraft:end_crystal");
        b.pop();

        b.comment("Custom Armor (damage absorption) from the flamethrower's armor shards. Each shard = +1 armor; armor soaks damage before health and resets on death. Not the same as vanilla armor points.").push("armor");
        ARMOR_CAP_FRACTION = b.comment("Max armor as a fraction of the player's max health (1.0 = up to 100% of max HP).").translation("doom_sg.config.armor.capFraction").defineInRange("capFraction", 1.0D, 0.0D, 100.0D);
        ARMOR_PER_SHARD_FRACTION = b.comment("Armor granted per shard, as a fraction of max health (0.01 = 1% of max HP each).").translation("doom_sg.config.armor.perShardFraction").defineInRange("perShardFraction", 0.01D, 0.0D, 100.0D);
        ARMOR_DROP_PER_SEC = b.comment("Base armor shards dropped per second by a burning, flame-hit creature.").translation("doom_sg.config.armor.dropPerSecond").defineInRange("dropPerSecond", 1, 0, 10000);
        ARMOR_DROP_ON_KILL = b.comment("Base armor shards dropped when a flame-burning creature is killed.").translation("doom_sg.config.armor.dropOnKill").defineInRange("dropOnKill", 10, 0, 10000);
        ARMOR_DROP_TIER_STEP = b.comment("Every this-many cannon tiers adds +1/sec and +dropOnKill on kill.").translation("doom_sg.config.armor.dropTierStep").defineInRange("dropTierStep", 10, 1, 1000);
        b.pop();

        b.comment("Life containers dropped by Blood Punch kills. Each heals a fraction of the player's max health on pickup; overheal is discarded.").push("life");
        LIFE_HEAL_FRACTION = b.comment("Heal per life container as a fraction of max health (0.20 = 20%).").translation("doom_sg.config.life.healFraction").defineInRange("healFraction", 0.20D, 0.0D, 100.0D);
        LIFE_DROP_MIN = b.comment("Minimum life containers dropped per Blood Punch kill.").translation("doom_sg.config.life.dropMin").defineInRange("dropMin", 1, 0, 10000);
        LIFE_DROP_MAX = b.comment("Maximum life containers dropped per Blood Punch kill.").translation("doom_sg.config.life.dropMax").defineInRange("dropMax", 2, 0, 10000);
        b.pop();

        b.comment("Shared behavior for armor-shard / life-container pickup orbs (XP-orb style).").push("pickup");
        ORB_PICKUP_RANGE = b.comment("How close (blocks) before an orb flies toward the player.").translation("doom_sg.config.pickup.range").defineInRange("range", 6.0D, 0.5D, 32.0D);
        ORB_LIFESPAN_SECONDS = b.comment("How long an uncollected orb lives before despawning.").translation("doom_sg.config.pickup.lifespanSeconds").defineInRange("lifespanSeconds", 300, 1, 100000);
        b.pop();

        b.comment("Cross-mod integration with 'Fungal Infection: Spore'. The ice bomb's debuffs last longer and deal bonus damage to any creature from this mod.").push("integration");
        SPORE_MOD_ID = b.comment("Mod id of Fungal Infection: Spore (entities in this namespace are treated as infected). Empty string disables the integration.").translation("doom_sg.config.integration.sporeModId").define("sporeModId", "spore");
        SPORE_DURATION_MULT = b.comment("Ice debuff duration multiplier against Spore creatures.").translation("doom_sg.config.integration.sporeDebuffMultiplier").defineInRange("sporeDebuffMultiplier", 2.0D, 1.0D, 100.0D);
        SPORE_DAMAGE = b.comment("Base ice damage dealt to Spore creatures (half-hearts), times the cannon tier multiplier.").translation("doom_sg.config.integration.sporeDamage").defineInRange("sporeDamage", 10.0D, 0.0D, 100000.0D);
        SPORE_DAMAGE_SCALE = b.comment("Spore ice damage bonus = this * player's current attack damage (1.5 = +150%).").translation("doom_sg.config.integration.sporeDamageScale").defineInRange("sporeDamageScale", 1.5D, 0.0D, 100.0D);
        b.pop();

        b.comment("Frag grenade (Fire Charge). Damage = base + atkScale * player attack damage.").push("frag");
        FRAG_MAX = b.comment("Max charges (ammo) you can hold.").translation("doom_sg.config.frag.maxCharges").defineInRange("maxCharges", 1, 1, 64);
        FRAG_RECHARGE = b.comment("Ticks to recharge one charge (20 = 1s).").translation("doom_sg.config.frag.rechargeTicks").defineInRange("rechargeTicks", 120, 1, 1_000_000);
        FRAG_DAMAGE = b.comment("Base explosion damage (half-hearts).").translation("doom_sg.config.frag.damage").defineInRange("damage", 15.0D, 0.0D, 100000.0D);
        FRAG_ATK_SCALE = b.comment("Bonus = this * player's current attack damage (1.0 = +100%).").translation("doom_sg.config.frag.atkScale").defineInRange("atkScale", 1.0D, 0.0D, 100.0D);
        FRAG_RADIUS = b.translation("doom_sg.config.frag.radius").defineInRange("radius", 2.5D, 0.5D, 20.0D);
        FRAG_SPEED = b.translation("doom_sg.config.frag.speed").defineInRange("speed", 1.6D, 0.1D, 5.0D);
        FRAG_TRAIL_COLOR = b.comment("Trail particle color (hex RGB, e.g. FF8000 orange).").translation("doom_sg.config.frag.trailColor").define("trailColor", "FF8000", Config::validHex);
        b.pop();

        b.comment("Ice bomb (Blue Ice). No damage - Slowness V, Weakness V, Vulnerability I to non-players.").push("ice");
        ICE_MAX = b.translation("doom_sg.config.ice.maxCharges").defineInRange("maxCharges", 1, 1, 64);
        ICE_RECHARGE = b.translation("doom_sg.config.ice.rechargeTicks").defineInRange("rechargeTicks", 200, 1, 1_000_000);
        ICE_DEBUFF_SECONDS = b.translation("doom_sg.config.ice.debuffSeconds").defineInRange("debuffSeconds", 10, 0, 600);
        ICE_RADIUS = b.translation("doom_sg.config.ice.radius").defineInRange("radius", 3.0D, 0.5D, 20.0D);
        ICE_SPEED = b.translation("doom_sg.config.ice.speed").defineInRange("speed", 1.6D, 0.1D, 5.0D);
        ICE_TRAIL_COLOR = b.comment("Trail particle color (hex RGB, e.g. 3380FF blue).").translation("doom_sg.config.ice.trailColor").define("trailColor", "3380FF", Config::validHex);
        b.pop();

        b.comment("Flame belch (Lava Bucket) - a cone of fire.").push("flame");
        FLAME_MAX = b.translation("doom_sg.config.flame.maxCharges").defineInRange("maxCharges", 1, 1, 64);
        FLAME_RECHARGE = b.translation("doom_sg.config.flame.rechargeTicks").defineInRange("rechargeTicks", 100, 1, 1_000_000);
        FLAME_BURN_SECONDS = b.translation("doom_sg.config.flame.burnSeconds").defineInRange("burnSeconds", 5, 0, 600);
        FLAME_DAMAGE = b.translation("doom_sg.config.flame.damage").defineInRange("damage", 10.0D, 0.0D, 100000.0D);
        FLAME_RANGE = b.comment("Cone length in blocks.").translation("doom_sg.config.flame.range").defineInRange("range", 11.0D, 1.0D, 40.0D);
        b.pop();

        b.comment("Ender pearl: teleport, then burst at the landing spot.").push("ender");
        ENDER_MAX = b.translation("doom_sg.config.ender.maxCharges").defineInRange("maxCharges", 1, 1, 64);
        ENDER_RECHARGE = b.translation("doom_sg.config.ender.rechargeTicks").defineInRange("rechargeTicks", 180, 1, 1_000_000);
        ENDER_DAMAGE = b.comment("Base impact damage (half-hearts).").translation("doom_sg.config.ender.damage").defineInRange("damage", 10.0D, 0.0D, 100000.0D);
        ENDER_ATK_SCALE = b.comment("Bonus = this * player's current attack damage.").translation("doom_sg.config.ender.atkScale").defineInRange("atkScale", 1.0D, 0.0D, 100.0D);
        ENDER_RADIUS = b.translation("doom_sg.config.ender.radius").defineInRange("radius", 2.0D, 0.5D, 20.0D);
        ENDER_INVULN_TICKS = b.comment("I-frames on arrival (10 = 0.5s).").translation("doom_sg.config.ender.invulnTicks").defineInRange("invulnTicks", 10, 0, 200);
        b.pop();

        b.comment("Dragon's breath: fire a bottle that bursts into a lingering damage cloud. Per-tick damage = (damage + atkScale * attack) * cannon tier multiplier.").push("dragon");
        DRAGON_MAX = b.translation("doom_sg.config.dragon.maxCharges").defineInRange("maxCharges", 1, 1, 64);
        DRAGON_RECHARGE = b.comment("Cooldown ticks (200 = 10s).").translation("doom_sg.config.dragon.rechargeTicks").defineInRange("rechargeTicks", 220, 1, 1_000_000);
        DRAGON_DAMAGE = b.comment("Base damage per interval (half-hearts).").translation("doom_sg.config.dragon.damage").defineInRange("damage", 5.0D, 0.0D, 100000.0D);
        DRAGON_ATK_SCALE = b.comment("Bonus per interval = this * attack damage (1.0 = +100%).").translation("doom_sg.config.dragon.atkScale").defineInRange("atkScale", 1.0D, 0.0D, 100.0D);
        DRAGON_RADIUS = b.comment("Cloud radius in blocks.").translation("doom_sg.config.dragon.radius").defineInRange("radius", 3.0D, 0.5D, 20.0D);
        DRAGON_DURATION_SECONDS = b.comment("How long the cloud lingers.").translation("doom_sg.config.dragon.durationSeconds").defineInRange("durationSeconds", 10, 1, 600);
        DRAGON_TICK_INTERVAL = b.comment("Ticks between damage pulses (20 = 1s).").translation("doom_sg.config.dragon.tickInterval").defineInRange("tickInterval", 20, 1, 200);
        DRAGON_SPEED = b.translation("doom_sg.config.dragon.speed").defineInRange("speed", 1.2D, 0.1D, 5.0D);
        DRAGON_SLOW_LEVEL = b.comment("Slowness level applied to non-players inside the dragon cloud (refreshed while inside).").translation("doom_sg.config.dragon.slowLevel").defineInRange("slowLevel", 2, 0, 255);
        DRAGON_WITHER_LEVEL = b.comment("Wither level applied to non-players inside the dragon cloud (refreshed while inside).").translation("doom_sg.config.dragon.witherLevel").defineInRange("witherLevel", 3, 0, 255);
        b.pop();

        b.comment("Blood punch. Damage = (base + atkScale * player attack damage) * cannon tier multiplier.").push("blood_punch");
        BP_MAX = b.translation("doom_sg.config.blood_punch.maxCharges").defineInRange("maxCharges", 1, 1, 64);
        BP_RECHARGE = b.translation("doom_sg.config.blood_punch.rechargeTicks").defineInRange("rechargeTicks", 160, 1, 1_000_000);
        BP_DAMAGE = b.comment("Base AoE damage (half-hearts).").translation("doom_sg.config.blood_punch.damage").defineInRange("damage", 18.0D, 0.0D, 100000.0D);
        BP_ATK_SCALE = b.comment("Bonus = this * player's current attack damage (2.0 = +200%).").translation("doom_sg.config.blood_punch.atkScale").defineInRange("atkScale", 2.0D, 0.0D, 100.0D);
        BP_RADIUS = b.comment("Cone radius in blocks from the player's eyes.").translation("doom_sg.config.blood_punch.radius").defineInRange("radius", 5.0D, 0.5D, 20.0D);
        BP_CONE_DEGREES = b.comment("Full cone angle in front of the player. Blood punch requires a target inside it, and only hits targets inside it.").translation("doom_sg.config.blood_punch.coneDegrees").defineInRange("coneDegrees", 120.0D, 1.0D, 360.0D);
        BP_KNOCKBACK = b.translation("doom_sg.config.blood_punch.knockback").defineInRange("knockback", 0.0D, 0.0D, 20.0D);
        BP_SWEEP_COLOR1 = b.comment("Sweep color 1 (hex RGB, default yellow).").translation("doom_sg.config.blood_punch.sweepColor1").define("sweepColor1", "FFD90D", Config::validHex);
        BP_SWEEP_COLOR2 = b.comment("Sweep color 2 (hex RGB, default near-black).").translation("doom_sg.config.blood_punch.sweepColor2").define("sweepColor2", "0D0D0D", Config::validHex);
        b.pop();

        b.comment("Nether Star ammo: a 5-shot wither-skull barrage. Magic damage = damage + atkScale * attack damage, x tier multiplier.").push("star");
        STAR_MAX = b.comment("Max charges (ammo) you can hold.").translation("doom_sg.config.star.maxCharges").defineInRange("maxCharges", 1, 1, 64);
        STAR_RECHARGE = b.comment("Cooldown ticks (300 = 15s).").translation("doom_sg.config.star.rechargeTicks").defineInRange("rechargeTicks", 300, 1, 1_000_000);
        STAR_DAMAGE = b.comment("Base magic damage per skull (half-hearts).").translation("doom_sg.config.star.damage").defineInRange("damage", 13.0D, 0.0D, 100000.0D);
        STAR_ATK_SCALE = b.comment("Bonus = this * player's current attack damage (1.5 = +150%).").translation("doom_sg.config.star.atkScale").defineInRange("atkScale", 1.5D, 0.0D, 100.0D);
        STAR_RADIUS = b.comment("Explosion radius per skull (blocks).").translation("doom_sg.config.star.radius").defineInRange("radius", 3.0D, 0.5D, 20.0D);
        STAR_COUNT = b.comment("Skulls per barrage (base, before the +1 wither-skull upgrade).").translation("doom_sg.config.star.count").defineInRange("count", 5, 1, 64);
        STAR_SPEED = b.comment("Skull launch speed (~2x vanilla wither skull).").translation("doom_sg.config.star.speed").defineInRange("speed", 2.4D, 0.1D, 6.0D);
        STAR_WITHER_LEVEL = b.comment("Wither level applied on hit (3 = Wither III).").translation("doom_sg.config.star.witherLevel").defineInRange("witherLevel", 3, 1, 255);
        STAR_WITHER_SECONDS = b.comment("Wither duration on hit (seconds).").translation("doom_sg.config.star.witherSeconds").defineInRange("witherSeconds", 6, 0, 600);
        STAR_BARRAGE_MAX = b.comment("Max +1-shot upgrades (template + wither skeleton skull).").translation("doom_sg.config.star.barrageMax").defineInRange("barrageMaxUpgrades", 1, 0, 16);
        STAR_CDR_ITEM = b.comment("Addition item (with netherite template) that gives the one-time -10% star cooldown.").translation("doom_sg.config.star.cdrItem").define("cdrItem", "minecraft:beacon");
        STAR_BARRAGE_ITEM = b.comment("Addition item (with netherite template) that adds +1 barrage shot.").translation("doom_sg.config.star.barrageItem").define("barrageItem", "minecraft:wither_skeleton_skull");
        b.pop();

        b.comment("Smoke bomb (Sand): a cloud that hides players from mob targeting (inside or behind it).").push("smoke");
        SMOKE_MAX = b.comment("Max charges (ammo) you can hold.").translation("doom_sg.config.smoke.maxCharges").defineInRange("maxCharges", 1, 1, 64);
        SMOKE_RECHARGE = b.comment("Cooldown ticks (400 = 20s).").translation("doom_sg.config.smoke.rechargeTicks").defineInRange("rechargeTicks", 400, 1, 1_000_000);
        SMOKE_RADIUS = b.comment("Smoke cloud radius (blocks).").translation("doom_sg.config.smoke.radius").defineInRange("radius", 5.0D, 1.0D, 32.0D);
        SMOKE_DURATION = b.comment("Smoke cloud duration (seconds).").translation("doom_sg.config.smoke.durationSeconds").defineInRange("durationSeconds", 15, 1, 600);
        b.pop();

        b.comment("Black hole (Echo Shard): a thrown gravity well that strongly pulls non-player mobs to its center (no damage).").push("black_hole");
        BH_MAX = b.comment("Max charges (ammo) you can hold.").translation("doom_sg.config.black_hole.maxCharges").defineInRange("maxCharges", 1, 1, 64);
        BH_RECHARGE = b.comment("Cooldown ticks (360 = 18s).").translation("doom_sg.config.black_hole.rechargeTicks").defineInRange("rechargeTicks", 360, 1, 1_000_000);
        BH_RADIUS = b.comment("Attraction radius in blocks.").translation("doom_sg.config.black_hole.radius").defineInRange("radius", 4.0D, 0.5D, 32.0D);
        BH_DURATION = b.comment("Field duration (seconds).").translation("doom_sg.config.black_hole.durationSeconds").defineInRange("durationSeconds", 5, 1, 600);
        BH_PULL = b.comment("Pull acceleration per tick toward the center (0.18 = strong).").translation("doom_sg.config.black_hole.pull").defineInRange("pull", 0.18D, 0.0D, 5.0D);
        BH_SPEED = b.comment("Projectile launch speed.").translation("doom_sg.config.black_hole.speed").defineInRange("speed", 1.4D, 0.1D, 5.0D);
        BH_UPGRADE_MAX = b.comment("Max disc-fragment upgrades (each -5% cooldown; the last one adds the finisher explosion).").translation("doom_sg.config.black_hole.upgradeMax").defineInRange("upgradeMaxLevels", 5, 1, 20);
        BH_UPGRADE_ITEM = b.comment("Addition item (with netherite template) that upgrades the black hole.").translation("doom_sg.config.black_hole.upgradeItem").define("upgradeItem", "minecraft:disc_fragment_5");
        BH_FINISHER_DAMAGE = b.comment("Finisher explosion base magic damage (half-hearts).").translation("doom_sg.config.black_hole.finisherDamage").defineInRange("finisherDamage", 12.0D, 0.0D, 100000.0D);
        BH_FINISHER_ATK_SCALE = b.comment("Finisher bonus = this * attack damage (1.25 = +125%).").translation("doom_sg.config.black_hole.finisherAtkScale").defineInRange("finisherAtkScale", 1.25D, 0.0D, 100.0D);
        BH_FINISHER_RADIUS = b.comment("Finisher explosion radius (blocks).").translation("doom_sg.config.black_hole.finisherRadius").defineInRange("finisherRadius", 5.0D, 0.5D, 32.0D);
        b.pop();

        b.comment("Touhou Little Maid integration: a maid wearing the cannon (any Curios slot) auto-fires by priority at her target.").push("maid");
        MAID_ENABLED = b.comment("Enable maids using the shoulder cannon. Requires Touhou Little Maid; no-op without it.").translation("doom_sg.config.maid.enabled").define("enabled", true);
        MAID_FIRE_INTERVAL = b.comment("Minimum ticks between a maid's shots, on top of each ammo's own cooldown (40 = 2s; anti-overpower).").translation("doom_sg.config.maid.fireInterval").defineInRange("fireIntervalTicks", 40, 0, 1_000_000);
        b.pop();

        b.comment("Vulnerability debuff: final damage taken * (1 + perLevel * level).").push("vulnerability");
        VULN_PER_LEVEL = b.translation("doom_sg.config.vulnerability.damagePerLevel").defineInRange("damagePerLevel", 0.25D, 0.0D, 100.0D);
        b.pop();

        b.comment("Shared grenade settings.").push("grenades");
        GRENADE_BREAKS_BLOCKS = b.comment("Whether frag grenades destroy terrain.").translation("doom_sg.config.grenades.breaksBlocks").define("breaksBlocks", false);
        b.pop();

        SPEC = b.build();
    }

    private static boolean validHex(Object o) {
        return o instanceof String s && s.replace("#", "").matches("[0-9a-fA-F]{6}");
    }

    /** Resolve an item id config value to an Item, falling back to {@code fallback} if missing/invalid. */
    public static Item resolveItem(ForgeConfigSpec.ConfigValue<String> cfg, Item fallback) {
        try {
            ResourceLocation rl = ResourceLocation.tryParse(cfg.get());
            if (rl != null) {
                Item item = ForgeRegistries.ITEMS.getValue(rl);
                if (item != null && item != Items.AIR) return item;
            }
        } catch (Exception ignored) {
            // fall through to default
        }
        return fallback;
    }

    private Config() {}
}
