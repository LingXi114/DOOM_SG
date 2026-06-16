package com.zhuanz.doomsg.item;

import com.zhuanz.doomsg.common.CrucibleLogic;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Crucible (裁决剑) — a DOOM energy sword. Two variants share one texture:
 * <ul>
 *   <li><b>charged</b>: 501 dmg / 2.0 speed / 3 durability. Right-click = "Crucible Cleave": an
 *       instant-kill zone in front. Each cleave spends one charge (durability); when spent, the
 *       held item is replaced by the depleted variant.</li>
 *   <li><b>depleted</b>: 16 dmg / 1.6 speed / unbreakable. A plain power sword, no cleave.</li>
 * </ul>
 * Normal melee and mining never consume durability — the 3 charges are spent only by the cleave.
 */
public class CrucibleItem extends SwordItem {

    private final boolean charged;

    public CrucibleItem(Tier tier, int attackDamage, float attackSpeed, Properties props, boolean charged) {
        super(tier, attackDamage, attackSpeed, props);
        this.charged = charged;
    }

    public boolean isCharged() {
        return charged;
    }

    /** A minimal Tier: only durability (uses) and the damage bonus matter; never repairable. */
    public static Tier tier(int uses, float dmgBonus) {
        return new Tier() {
            @Override public int getUses() { return uses; }
            @Override public float getSpeed() { return 1.0F; }
            @Override public float getAttackDamageBonus() { return dmgBonus; }
            @Override public int getLevel() { return 4; }
            @Override public int getEnchantmentValue() { return 0; }
            @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
        };
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true; // deal damage via the attribute, but never lose durability on a normal hit
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        return true; // no durability loss from mining either
    }

    @Override
    public boolean isFireResistant() {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!charged) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            CrucibleLogic.cleave(sp, hand, stack);
        }
        player.getCooldowns().addCooldown(this, 10);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (charged) {
            tooltip.add(Component.translatable("tooltip.doom_sg.crucible.1").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable("tooltip.doom_sg.crucible.2").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.doom_sg.crucible.depleted").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
