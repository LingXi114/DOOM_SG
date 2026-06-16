package com.zhuanz.doomsg;

import com.zhuanz.doomsg.network.ModNetwork;
import com.zhuanz.doomsg.registry.ModEffects;
import com.zhuanz.doomsg.registry.ModEntities;
import com.zhuanz.doomsg.registry.ModItems;
import com.zhuanz.doomsg.registry.ModMenus;
import com.zhuanz.doomsg.registry.ModRecipes;
import com.zhuanz.doomsg.registry.ModSounds;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DoomSG.MODID)
public class DoomSG {

    public static final String MODID = "doom_sg";

    /** The COMMON config handle, captured so {@code /doom reload} can re-read just this mod's file. */
    public static ModConfig COMMON_CONFIG;

    public DoomSG() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModSounds.SOUNDS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModRecipes.SERIALIZERS.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(this::onConfigLoad);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }

    private void onConfigLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getType() == ModConfig.Type.COMMON) {
            COMMON_CONFIG = event.getConfig();
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
