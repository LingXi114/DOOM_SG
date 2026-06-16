package com.zhuanz.doomsg.registry;

import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.inventory.ShoulderCannonMenu;
import com.zhuanz.doomsg.inventory.SyringeMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(ForgeRegistries.MENU_TYPES, DoomSG.MODID);

    public static final RegistryObject<MenuType<ShoulderCannonMenu>> SHOULDER_CANNON =
        MENUS.register("shoulder_cannon", () -> IForgeMenuType.create(ShoulderCannonMenu::new));

    public static final RegistryObject<MenuType<SyringeMenu>> SYRINGE =
        MENUS.register("syringe", () -> IForgeMenuType.create(SyringeMenu::new));

    private ModMenus() {}
}
