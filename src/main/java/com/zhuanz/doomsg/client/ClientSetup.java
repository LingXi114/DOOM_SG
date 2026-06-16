package com.zhuanz.doomsg.client;

import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.registry.ModEntities;
import com.zhuanz.doomsg.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = DoomSG.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.SHOULDER_CANNON.get(), ShoulderCannonScreen::new);
            MenuScreens.register(ModMenus.SYRINGE.get(), SyringeScreen::new);
        });
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(KeyBinds.SLOT_1);
        event.register(KeyBinds.SLOT_2);
        event.register(KeyBinds.SLOT_3);
        event.register(KeyBinds.SLOT_4);
        event.register(KeyBinds.BLOOD_PUNCH);
        event.register(KeyBinds.SYRINGE_UP);
        event.register(KeyBinds.SYRINGE_DOWN);
        event.register(KeyBinds.SYRINGE_INJECT);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FRAG_GRENADE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.ICE_GRENADE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.ENDER_PEARL.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_BREATH.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAGON_BREATH_CLOUD.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.DOOM_ORB.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.NETHER_SKULL.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.WITHER_STAR_BARRAGE.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.SMOKE_CLOUD.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.SMOKE_BOMB.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.NETHER_BURST.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.BLACK_HOLE_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.BLACK_HOLE_FIELD.get(), NoopRenderer::new);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("doom_sg_hud", DoomHud.OVERLAY);
        event.registerAbove(VanillaGuiOverlay.PLAYER_HEALTH.id(), "doom_sg_armor", ArmorHud.OVERLAY);
        event.registerAboveAll("doom_sg_syringe", SyringeHud.OVERLAY);
    }

    private ClientSetup() {}
}
