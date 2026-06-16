package com.zhuanz.doomsg.recipe;

import com.google.gson.JsonObject;
import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.common.CannonTier;
import com.zhuanz.doomsg.registry.ModItems;
import com.zhuanz.doomsg.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;

/**
 * The shoulder cannon's smithing-table upgrades, all in one recipe (all materials are
 * configurable item ids). Slots: 0 = template, 1 = base (cannon), 2 = addition.
 *
 * <ul>
 *   <li>empty template + diamond block  => +1 tier (while tier &lt; diamondTierLimit)</li>
 *   <li>empty template + netherite block => +netheriteStep tiers (while tier in [limit, cap))</li>
 *   <li>empty template + nether star     => +1 star, raising the tier cap (while stars &lt; maxStars)</li>
 *   <li>netherite template + ender chest => one-time +1 global ammo reserve (while tier &gt;= baseMaxTier)</li>
 * </ul>
 *
 * <p>Output preserves all cannon NBT (unlocked items, etc.) and only edits the upgrade fields.
 */
public class CannonUpgradeRecipe implements SmithingRecipe {

    private final ResourceLocation id;

    public CannonUpgradeRecipe(ResourceLocation id) {
        this.id = id;
    }

    private static Item diamondItem()  { return Config.resolveItem(Config.DIAMOND_ITEM, Items.DIAMOND_BLOCK); }
    private static Item netheriteItem(){ return Config.resolveItem(Config.NETHERITE_ITEM, Items.NETHERITE_BLOCK); }
    private static Item capItem()      { return Config.resolveItem(Config.CAP_ITEM, Items.NETHER_STAR); }
    private static Item ammoTemplate() { return Config.resolveItem(Config.AMMO_TEMPLATE_ITEM, Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE); }
    private static Item ammoItem()     { return Config.resolveItem(Config.AMMO_ITEM, Items.ENDER_CHEST); }
    private static Item flameItem()    { return Config.resolveItem(Config.FLAME_UPGRADE_ITEM, Items.BLAZE_ROD); }
    private static Item dragonItem()   { return Config.resolveItem(Config.DRAGON_UPGRADE_ITEM, Items.END_CRYSTAL); }
    private static Item starCdrItem()     { return Config.resolveItem(Config.STAR_CDR_ITEM, Items.BEACON); }
    private static Item starBarrageItem() { return Config.resolveItem(Config.STAR_BARRAGE_ITEM, Items.WITHER_SKELETON_SKULL); }
    private static Item bhUpgradeItem()   { return Config.resolveItem(Config.BH_UPGRADE_ITEM, Items.DISC_FRAGMENT_5); }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.isEmpty() || stack.is(ammoTemplate());
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return stack.is(ModItems.SHOULDER_CANNON.get());
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return stack.is(diamondItem()) || stack.is(netheriteItem()) || stack.is(capItem()) || stack.is(ammoItem())
            || stack.is(flameItem()) || stack.is(dragonItem())
            || stack.is(starCdrItem()) || stack.is(starBarrageItem()) || stack.is(bhUpgradeItem());
    }

    @Override
    public boolean matches(Container container, Level level) {
        if (!Config.MOD_ENABLED.get()) return false;
        ItemStack template = container.getItem(0);
        ItemStack base = container.getItem(1);
        ItemStack addition = container.getItem(2);
        if (!isBaseIngredient(base)) return false;

        // One-time ammo-reserve upgrade: smithing template + ender chest, tier >= baseMaxTier.
        if (template.is(ammoTemplate()) && addition.is(ammoItem())) {
            return CannonTier.canAmmoBoost(base);
        }
        // Nether Star upgrades: smithing template + beacon (-10% cooldown) / wither skull (+1 shot).
        if (template.is(ammoTemplate()) && addition.is(starCdrItem())) {
            return CannonTier.canUpgradeStarCdr(base);
        }
        if (template.is(ammoTemplate()) && addition.is(starBarrageItem())) {
            return CannonTier.canUpgradeStarBarrage(base);
        }
        if (template.is(ammoTemplate()) && addition.is(bhUpgradeItem())) {
            return CannonTier.canUpgradeBh(base);
        }
        // Everything else requires an empty template slot.
        if (!template.isEmpty()) return false;
        if (addition.is(diamondItem())) return CannonTier.canUpgradeWithDiamond(CannonTier.getTier(base));
        if (addition.is(netheriteItem())) return CannonTier.canUpgradeWithNetherite(base);
        if (addition.is(capItem())) return CannonTier.canRaiseCap(base);
        if (addition.is(flameItem())) return CannonTier.canUpgradeBurn(base);
        if (addition.is(dragonItem())) return CannonTier.canUpgradeDragon(base);
        return false;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        ItemStack template = container.getItem(0);
        ItemStack base = container.getItem(1);
        ItemStack addition = container.getItem(2);
        ItemStack out = base.copy();
        out.setCount(1);

        if (template.is(ammoTemplate()) && addition.is(ammoItem())) {
            CannonTier.setAmmoBoost(out, true);
            return out;
        }
        if (template.is(ammoTemplate()) && addition.is(starCdrItem())) {
            CannonTier.setStarCdr(out, true);
            return out;
        }
        if (template.is(ammoTemplate()) && addition.is(starBarrageItem())) {
            CannonTier.setStarBarrage(out, CannonTier.getStarBarrage(base) + 1);
            return out;
        }
        if (template.is(ammoTemplate()) && addition.is(bhUpgradeItem())) {
            CannonTier.setBhUpgrade(out, CannonTier.getBhUpgrade(base) + 1);
            return out;
        }
        int tier = CannonTier.getTier(base);
        if (addition.is(capItem())) {
            CannonTier.setStars(out, CannonTier.getStars(base) + 1);
        } else if (addition.is(netheriteItem())) {
            CannonTier.setTier(out, Math.min(CannonTier.tierCap(base), tier + CannonTier.netheriteStep()));
        } else if (addition.is(flameItem())) {
            CannonTier.setFlameBurnBonus(out, CannonTier.getFlameBurnBonus(base) + 1);
        } else if (addition.is(dragonItem())) {
            CannonTier.setDragonUpgrades(out, CannonTier.getDragonUpgrades(base) + 1);
        } else { // diamond
            CannonTier.setTier(out, tier + 1);
        }
        return out;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return new ItemStack(ModItems.SHOULDER_CANNON.get());
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CANNON_UPGRADE.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeType.SMITHING;
    }

    /** No-parameter serializer: the recipe carries no data, only behavior. */
    public static class Serializer implements RecipeSerializer<CannonUpgradeRecipe> {
        @Override
        public CannonUpgradeRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new CannonUpgradeRecipe(id);
        }

        @Override
        public CannonUpgradeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new CannonUpgradeRecipe(id);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, CannonUpgradeRecipe recipe) {
            // nothing to write
        }
    }
}
