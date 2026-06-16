package com.zhuanz.doomsg.inventory;

import com.zhuanz.doomsg.common.CannonTier;
import com.zhuanz.doomsg.item.ShoulderCannonItem;
import com.zhuanz.doomsg.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * Container menu for the shoulder cannon's configuration inventory. The inventory lives
 * inside the cannon ItemStack's NBT, so slotted items persist and are never consumed.
 * The cannon exposes 3 slots normally and a 4th once it reaches max tier.
 */
public class ShoulderCannonMenu extends AbstractContainerMenu {

    private final ItemStack cannon;
    private final InteractionHand hand;
    private final CannonInventory inventory;
    private final int cannonSlots;

    /** Network factory (client side). */
    public ShoulderCannonMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readEnum(InteractionHand.class));
    }

    /** Direct factory (server side). */
    public ShoulderCannonMenu(int id, Inventory playerInv, InteractionHand hand) {
        super(ModMenus.SHOULDER_CANNON.get(), id);
        this.hand = hand;
        this.cannon = playerInv.player.getItemInHand(hand);
        this.cannonSlots = CannonTier.slotCount(cannon);
        this.inventory = new CannonInventory(cannon, cannonSlots);

        for (int i = 0; i < cannonSlots; i++) {
            this.addSlot(new SlotItemHandler(inventory, i, 62 + i * 18, 35));
        }
        addPlayerInventory(playerInv);
    }

    private void addPlayerInventory(Inventory inv) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getItemInHand(hand).getItem() instanceof ShoulderCannonItem
            && player.getItemInHand(hand) == cannon;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < cannonSlots) {
                // cannon -> player inventory
                if (!this.moveItemStackTo(stack, cannonSlots, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // player inventory -> cannon
                if (!this.moveItemStackTo(stack, 0, cannonSlots, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    /** Backing handler that writes its contents straight into the cannon's NBT. */
    private static class CannonInventory extends ItemStackHandler {
        private final ItemStack cannon;

        CannonInventory(ItemStack cannon, int size) {
            super(size);
            this.cannon = cannon;
            if (cannon.hasTag() && cannon.getTag().contains("Inventory")) {
                deserializeNBT(cannon.getTag().getCompound("Inventory"));
            }
            // The cannon may have just reached max tier (NBT saved at the smaller size) —
            // grow to the current slot count, preserving the existing items.
            if (getSlots() < size) {
                ItemStack[] kept = new ItemStack[getSlots()];
                for (int i = 0; i < kept.length; i++) kept[i] = getStackInSlot(i);
                setSize(size);
                for (int i = 0; i < kept.length; i++) setStackInSlot(i, kept[i]);
            }
        }

        @Override
        protected void onContentsChanged(int slot) {
            cannon.getOrCreateTag().put("Inventory", serializeNBT());
        }
    }
}
