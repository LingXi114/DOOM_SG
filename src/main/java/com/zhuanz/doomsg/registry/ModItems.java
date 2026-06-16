package com.zhuanz.doomsg.registry;

import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.item.CrucibleItem;
import com.zhuanz.doomsg.item.ShoulderCannonItem;
import com.zhuanz.doomsg.item.SyringeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, DoomSG.MODID);

    public static final RegistryObject<Item> SHOULDER_CANNON = ITEMS.register("shoulder_cannon",
        () -> new ShoulderCannonItem(new Item.Properties().stacksTo(1).fireResistant()));

    /** Armor shard — flavor/loot item; primarily exists as the pickup-orb sprite. */
    public static final RegistryObject<Item> ARMOR_SHARD = ITEMS.register("armor_shard",
        () -> new Item(new Item.Properties()));

    /** Life container — flavor/loot item; primarily exists as the pickup-orb sprite. */
    public static final RegistryObject<Item> LIFE_CONTAINER = ITEMS.register("life_container",
        () -> new Item(new Item.Properties()));

    /** The Crucible (裁决剑) — charged: 501 dmg / 2.0 speed / 3 charges, right-click cleave. */
    public static final RegistryObject<Item> CRUCIBLE = ITEMS.register("crucible",
        () -> new CrucibleItem(CrucibleItem.tier(3, 0F), 500, -2.0F,
            new Item.Properties().rarity(Rarity.EPIC).fireResistant(), true));

    /** Depleted Crucible — 16 dmg / 1.6 speed / unbreakable, no cleave (the spent substitute). */
    public static final RegistryObject<Item> CRUCIBLE_DEPLETED = ITEMS.register("crucible_depleted",
        () -> new CrucibleItem(CrucibleItem.tier(0, 0F), 15, -2.4F,
            new Item.Properties().rarity(Rarity.RARE).fireResistant(), false));

    /** Med Syringe (药剂针) — a Curios injector loaded with potions. */
    public static final RegistryObject<Item> SYRINGE = ITEMS.register("syringe",
        () -> new SyringeItem(new Item.Properties().stacksTo(1)));

    private ModItems() {}
}
