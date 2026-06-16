package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.registry.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.Optional;

/** Bridges to the Curios API: find the worn shoulder cannon and read its slots. */
public final class CuriosIntegration {

    /** The shoulder cannon currently worn by the entity, if any (works for players AND maids). */
    public static Optional<ItemStack> getShoulderCannon(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity).resolve()
            .flatMap(handler -> handler.findFirstCurio(ModItems.SHOULDER_CANNON.get()))
            .map(SlotResult::stack);
    }

    /** The Med Syringe currently worn by the player, if any (works client + server). */
    public static Optional<ItemStack> getSyringe(Player player) {
        return CuriosApi.getCuriosInventory(player).resolve()
            .flatMap(handler -> handler.findFirstCurio(ModItems.SYRINGE.get()))
            .map(SlotResult::stack);
    }

    /** True if the cannon's config inventory contains the given unlock item in any slot. */
    public static boolean unlocked(ItemStack cannon, Item unlockItem) {
        if (cannon == null || cannon.isEmpty() || !cannon.hasTag() || !cannon.getTag().contains("Inventory")) {
            return false;
        }
        ItemStackHandler handler = new ItemStackHandler(CannonTier.MAX_SLOTS);
        handler.deserializeNBT(cannon.getTag().getCompound("Inventory"));
        for (int i = 0; i < handler.getSlots(); i++) {
            if (handler.getStackInSlot(i).is(unlockItem)) {
                return true;
            }
        }
        return false;
    }

    /** The item slotted into the cannon's config inventory at the given index (EMPTY if none). */
    public static ItemStack itemInSlot(ItemStack cannon, int slot) {
        if (cannon == null || cannon.isEmpty() || !cannon.hasTag() || !cannon.getTag().contains("Inventory")) {
            return ItemStack.EMPTY;
        }
        ItemStackHandler handler = new ItemStackHandler(CannonTier.MAX_SLOTS);
        handler.deserializeNBT(cannon.getTag().getCompound("Inventory"));
        if (slot < 0 || slot >= handler.getSlots()) return ItemStack.EMPTY;
        return handler.getStackInSlot(slot);
    }

    private CuriosIntegration() {}
}
