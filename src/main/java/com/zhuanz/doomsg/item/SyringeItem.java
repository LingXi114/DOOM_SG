package com.zhuanz.doomsg.item;

import com.zhuanz.doomsg.common.SyringeLogic;
import com.zhuanz.doomsg.inventory.SyringeMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Med Syringe (药剂针) — a Curios injector. Right-click in hand opens a loading GUI (up to 16
 * potion types, 5 bottles each, stored in NBT). While worn, select a loaded potion with the syringe
 * keys and inject it (instant-heal scales with potion level; splash/lingering hit nearby players).
 */
public class SyringeItem extends Item implements ICurioItem {

    public SyringeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("item.doom_sg.syringe");
                }
                @Nullable
                @Override
                public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
                    return new SyringeMenu(id, inv, hand);
                }
            }, buf -> buf.writeEnum(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean hasCurioCapability(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return true; // any curios slot
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.doom_sg.syringe.1").withStyle(ChatFormatting.GRAY));
        if (Screen.hasShiftDown()) {
            ItemStackHandler h = SyringeLogic.readHandler(stack);
            boolean any = false;
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack p = h.getStackInSlot(i);
                if (!p.isEmpty()) {
                    any = true;
                    tooltip.add(Component.literal(" • ").append(p.getHoverName())
                        .append(Component.literal(" ×" + p.getCount())).withStyle(ChatFormatting.AQUA));
                }
            }
            if (!any) tooltip.add(Component.translatable("tooltip.doom_sg.syringe.empty").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.doom_sg.syringe.2").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
