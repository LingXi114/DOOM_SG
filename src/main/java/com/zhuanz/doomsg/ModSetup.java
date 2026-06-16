package com.zhuanz.doomsg;

import com.zhuanz.doomsg.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Mod-bus common setup (creative tab placement). */
@Mod.EventBusSubscriber(modid = DoomSG.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModSetup {

    @SubscribeEvent
    public static void buildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.SHOULDER_CANNON.get());
            event.accept(ModItems.CRUCIBLE.get());
            event.accept(ModItems.CRUCIBLE_DEPLETED.get());
            event.accept(ModItems.ARMOR_SHARD.get());
            event.accept(ModItems.LIFE_CONTAINER.get());
            event.accept(ModItems.SYRINGE.get());
        }
    }

    private ModSetup() {}
}
