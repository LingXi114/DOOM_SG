package com.zhuanz.doomsg.inventory;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.common.SyringeLogic;
import com.zhuanz.doomsg.item.SyringeItem;
import com.zhuanz.doomsg.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * Loading GUI for the Med Syringe. 16 syringe slots (potions only) live in the syringe ItemStack's
 * NBT. Because vanilla potions are maxStackSize 1, the standard container click/merge logic can't
 * stack them, so we hand-handle clicks + shift-clicks on the syringe slots to stack the same potion
 * up to {@code maxStackPerType} (default 5) per slot.
 */
public class SyringeMenu extends AbstractContainerMenu {

    private final ItemStack syringe;
    private final InteractionHand hand;
    private final SyringeInventory inventory;

    public SyringeMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readEnum(InteractionHand.class));
    }

    public SyringeMenu(int id, Inventory playerInv, InteractionHand hand) {
        super(ModMenus.SYRINGE.get(), id);
        this.hand = hand;
        this.syringe = playerInv.player.getItemInHand(hand);
        this.inventory = new SyringeInventory(syringe);

        // 16 syringe slots: 2 rows x 8.
        for (int i = 0; i < SyringeLogic.SLOTS; i++) {
            int row = i / 8, col = i % 8;
            this.addSlot(new PotionSlot(inventory, i, 8 + col * 18, 20 + row * 18));
        }
        // player inventory + hotbar
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 102 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 162));
        }
    }

    private int maxStack() {
        return Config.SYRINGE_MAX_STACK.get();
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getItemInHand(hand).getItem() instanceof SyringeItem
            && player.getItemInHand(hand) == syringe;
    }

    /** Custom click handling for the 16 syringe slots so same-type potions stack up to the max. */
    @Override
    public void clicked(int slotId, int dragType, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < SyringeLogic.SLOTS
                && (clickType == ClickType.PICKUP || clickType == ClickType.QUICK_MOVE) == false) {
            super.clicked(slotId, dragType, clickType, player);
            return;
        }
        if (slotId >= 0 && slotId < SyringeLogic.SLOTS && clickType == ClickType.PICKUP) {
            ItemStack carried = this.getCarried();
            ItemStack inSlot = inventory.getStackInSlot(slotId);
            if (!carried.isEmpty() && SyringeLogic.isPotion(carried)) {
                if (inSlot.isEmpty()) {
                    ItemStack one = carried.copy();
                    one.setCount(1);
                    inventory.setStackInSlot(slotId, one);
                    carried.shrink(1);
                } else if (ItemStack.isSameItemSameTags(inSlot, carried) && inSlot.getCount() < maxStack()) {
                    inSlot.grow(1);
                    inventory.setStackInSlot(slotId, inSlot);
                    carried.shrink(1);
                }
                this.setCarried(carried);
            } else if (carried.isEmpty() && !inSlot.isEmpty()) {
                ItemStack one = inSlot.copy();
                one.setCount(1);
                inSlot.shrink(1);
                inventory.setStackInSlot(slotId, inSlot.isEmpty() ? ItemStack.EMPTY : inSlot);
                this.setCarried(one);
            }
            return;
        }
        super.clicked(slotId, dragType, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();

        if (index < SyringeLogic.SLOTS) {
            // syringe -> player inventory, one bottle at a time
            ItemStack one = stack.copy();
            one.setCount(1);
            if (!this.moveItemStackTo(one, SyringeLogic.SLOTS, this.slots.size(), true)) return ItemStack.EMPTY;
            stack.shrink(1 - one.getCount()); // one.getCount() is 0 if moved, 1 if not
            inventory.setStackInSlot(index, stack.isEmpty() ? ItemStack.EMPTY : stack);
            return ItemStack.EMPTY;
        }

        // player inventory -> syringe: only potions, merge up to max
        if (!SyringeLogic.isPotion(stack)) return ItemStack.EMPTY;
        int max = maxStack();
        // merge into a matching slot
        for (int i = 0; i < SyringeLogic.SLOTS && !stack.isEmpty(); i++) {
            ItemStack s = inventory.getStackInSlot(i);
            if (!s.isEmpty() && ItemStack.isSameItemSameTags(s, stack) && s.getCount() < max) {
                int move = Math.min(stack.getCount(), max - s.getCount());
                s.grow(move);
                inventory.setStackInSlot(i, s);
                stack.shrink(move);
            }
        }
        // fill empty slots
        for (int i = 0; i < SyringeLogic.SLOTS && !stack.isEmpty(); i++) {
            if (inventory.getStackInSlot(i).isEmpty()) {
                int move = Math.min(stack.getCount(), max);
                ItemStack put = stack.copy();
                put.setCount(move);
                inventory.setStackInSlot(i, put);
                stack.shrink(move);
            }
        }
        slot.setChanged();
        return ItemStack.EMPTY;
    }

    /** Drop nothing back; the syringe NBT holds everything. */
    @Override
    public void removed(Player player) {
        super.removed(player);
    }

    private static class PotionSlot extends SlotItemHandler {
        PotionSlot(ItemStackHandler h, int idx, int x, int y) {
            super(h, idx, x, y);
        }
        @Override public boolean mayPlace(ItemStack stack) {
            return SyringeLogic.isPotion(stack);
        }
        @Override public int getMaxStackSize() {
            return Config.SYRINGE_MAX_STACK.get();
        }
        @Override public int getMaxStackSize(ItemStack stack) {
            return Config.SYRINGE_MAX_STACK.get();
        }
    }

    /** Backing handler that writes straight into the syringe NBT and allows stacking past 1. */
    private static class SyringeInventory extends ItemStackHandler {
        private final ItemStack syringe;

        SyringeInventory(ItemStack syringe) {
            super(SyringeLogic.SLOTS);
            this.syringe = syringe;
            if (syringe.hasTag() && syringe.getTag().contains(SyringeLogic.POTIONS_KEY)) {
                deserializeNBT(syringe.getTag().getCompound(SyringeLogic.POTIONS_KEY));
            }
        }

        @Override public int getSlotLimit(int slot) {
            return Config.SYRINGE_MAX_STACK.get();
        }
        @Override protected int getStackLimit(int slot, ItemStack stack) {
            return getSlotLimit(slot); // ignore the item's own maxStackSize (potions are 1)
        }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return SyringeLogic.isPotion(stack);
        }
        @Override protected void onContentsChanged(int slot) {
            syringe.getOrCreateTag().put(SyringeLogic.POTIONS_KEY, serializeNBT());
        }
    }
}
