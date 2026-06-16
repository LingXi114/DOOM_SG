package com.zhuanz.doomsg.item;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.common.CannonTier;
import com.zhuanz.doomsg.inventory.ShoulderCannonMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The shoulder cannon — a Curios accessory. Right-clicking in hand opens its config GUI;
 * slotted items only unlock abilities (never consumed). Its NBT tier scales every DOOM SG
 * ability; smithing-table upgrades raise the tier, the tier cap (nether stars), and the
 * one-time ammo reserve. Hold Sneak to expand the tooltip into full details.
 */
public class ShoulderCannonItem extends Item implements ICurioItem {

    public ShoulderCannonItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("item.doom_sg.shoulder_cannon");
                }
                @Nullable
                @Override
                public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
                    return new ShoulderCannonMenu(id, inv, hand);
                }
            }, buf -> buf.writeEnum(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** Ensure Curios attaches the curio capability to this item. */
    @Override
    public boolean hasCurioCapability(ItemStack stack) {
        return true;
    }

    /** Equippable in ANY curios slot. */
    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    // ---- DOOM Slayer advancement: granted from code once the cannon reaches its current cap ----

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof ServerPlayer sp && level.getGameTime() % 20L == 0L) {
            tryAwardSlayer(sp, stack);
        }
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (slotContext.entity() instanceof ServerPlayer sp
                && !sp.level().isClientSide && sp.level().getGameTime() % 20L == 0L) {
            tryAwardSlayer(sp, stack);
        }
    }

    private static void tryAwardSlayer(ServerPlayer sp, ItemStack stack) {
        if (!CannonTier.isMaxed(stack)) return;
        Advancement adv = sp.server.getAdvancements().getAdvancement(new ResourceLocation(DoomSG.MODID, "slayer"));
        if (adv != null) sp.getAdvancements().award(adv, "max_tier");
    }

    // ---- tooltip ----

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int tier = CannonTier.getTier(stack);
        int cap = CannonTier.tierCap(stack);
        tooltip.add(Component.translatable("tooltip.doom_sg.tier", tier, cap).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.doom_sg.mult", String.format("%.2f", CannonTier.multiplier(tier)))
            .withStyle(ChatFormatting.RED));

        // Flavor: the two shoulder weapons + the slot system.
        tooltip.add(Component.translatable("tooltip.doom_sg.lore.left").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.translatable("tooltip.doom_sg.lore.right").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.translatable("tooltip.doom_sg.lore.misc").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));

        if (Screen.hasShiftDown()) {
            appendDetails(stack, tooltip, tier, cap);
        } else {
            appendNextStep(stack, tooltip, tier, cap);
            // Always show which item unlocks which ammo (the key info players need).
            tooltip.add(Component.translatable("tooltip.doom_sg.shoulder_cannon.3").withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("tooltip.doom_sg.hint_expand").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private void appendNextStep(ItemStack stack, List<Component> tooltip, int tier, int cap) {
        if (CannonTier.canUpgradeWithDiamond(tier)) {
            tooltip.add(Component.translatable("tooltip.doom_sg.next.diamond", CannonTier.diamondLimit() - tier)
                .withStyle(ChatFormatting.AQUA));
        } else if (CannonTier.canUpgradeWithNetherite(stack)) {
            tooltip.add(Component.translatable("tooltip.doom_sg.next.netherite", CannonTier.netheriteStep())
                .withStyle(ChatFormatting.DARK_PURPLE));
        } else if (CannonTier.canRaiseCap(stack)) {
            tooltip.add(Component.translatable("tooltip.doom_sg.next.cap", CannonTier.capStep())
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            tooltip.add(Component.translatable("tooltip.doom_sg.next.maxed", cap).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    private void appendDetails(ItemStack stack, List<Component> tooltip, int tier, int cap) {
        int cdrPercent = (int) Math.round((1.0D - CannonTier.cooldownFactor(tier)) * 100.0D);

        tooltip.add(Component.translatable("tooltip.doom_sg.hdr.perks").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.doom_sg.perk.range", CannonTier.rangeBonus(tier)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.perk.cooldown", cdrPercent + "%").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.perk.vuln", CannonTier.vulnerabilityBonus(tier)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.perk.duration", CannonTier.debuffBonusSeconds(tier)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.perk.stars", CannonTier.getStars(stack), CannonTier.maxStars()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(CannonTier.hasAmmoBoost(stack)
            ? "tooltip.doom_sg.perk.ammo_yes" : "tooltip.doom_sg.perk.ammo_no").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.perk.slots", CannonTier.slotCount(stack)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.perk.flame_burn", CannonTier.flameBurnSeconds(stack)).withStyle(ChatFormatting.GRAY));
        int dragonPercent = (int) Math.round(Config.DRAGON_UP_AMOUNT.get() * 100) * CannonTier.getDragonUpgrades(stack);
        tooltip.add(Component.translatable("tooltip.doom_sg.perk.dragon_up", dragonPercent,
            CannonTier.getDragonUpgrades(stack), CannonTier.maxDragonUpgrades()).withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.translatable("tooltip.doom_sg.hdr.ammo").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.doom_sg.ammo.frag").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.ammo.ice").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.ammo.flame").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.ammo.ender").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.ammo.dragon").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.ammo.blood_punch").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.ammo.wither_star").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.ammo.smoke").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.ammo.black_hole").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.ammo.armor").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.ammo.life",
            (int) Math.round(Config.LIFE_HEAL_FRACTION.get() * 100)).withStyle(ChatFormatting.DARK_GRAY));

        tooltip.add(Component.translatable("tooltip.doom_sg.hdr.upgrade").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.doom_sg.up.diamond", CannonTier.diamondLimit()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.doom_sg.up.netherite", CannonTier.netheriteStep()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.doom_sg.up.star", CannonTier.capStep(), CannonTier.maxStars()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.doom_sg.up.ammo", CannonTier.maxBaseTier()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.doom_sg.up.flame", CannonTier.maxFlameBurnUpgrades()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.doom_sg.up.dragon",
            (int) Math.round(Config.DRAGON_UP_AMOUNT.get() * 100),
            Config.DRAGON_UP_TIER1.get(), Config.DRAGON_UP_TIER2.get()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.doom_sg.up.star_cdr").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.doom_sg.up.star_barrage", CannonTier.maxStarBarrage()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.doom_sg.up.bh", CannonTier.maxBhUpgrade()).withStyle(ChatFormatting.AQUA));

        tooltip.add(Component.translatable("tooltip.doom_sg.shoulder_cannon.1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.doom_sg.shoulder_cannon.2").withStyle(ChatFormatting.GRAY));
    }
}
