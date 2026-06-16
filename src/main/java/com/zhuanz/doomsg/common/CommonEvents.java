package com.zhuanz.doomsg.common;

import com.zhuanz.doomsg.DoomSG;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server events: sync charges on login/respawn and carry them across death. */
@Mod.EventBusSubscriber(modid = DoomSG.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommonEvents {

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            Charges.sync(sp);
            DoomArmor.sync(sp);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        Charges.copy(event.getOriginal(), event.getEntity());
        // Custom armor intentionally NOT copied: it resets on death.
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            Charges.sync(sp);
            DoomArmor.sync(sp);
        }
    }

    private CommonEvents() {}
}
