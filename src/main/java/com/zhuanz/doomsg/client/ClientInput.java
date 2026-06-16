package com.zhuanz.doomsg.client;

import com.zhuanz.doomsg.DoomSG;
import com.zhuanz.doomsg.common.Abilities;
import com.zhuanz.doomsg.network.ModNetwork;
import com.zhuanz.doomsg.network.SyringeInjectPacket;
import com.zhuanz.doomsg.network.SyringeSelectPacket;
import com.zhuanz.doomsg.network.UseAbilityPacket;
import com.zhuanz.doomsg.network.UseSlotPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only: poll keybinds and notify the server. Slot keys map to cannon slots. */
@Mod.EventBusSubscriber(modid = DoomSG.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientInput {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        sendSlot(KeyBinds.SLOT_1, 0);
        sendSlot(KeyBinds.SLOT_2, 1);
        sendSlot(KeyBinds.SLOT_3, 2);
        sendSlot(KeyBinds.SLOT_4, 3);
        sendAbility(KeyBinds.BLOOD_PUNCH, Abilities.Type.BLOOD_PUNCH);

        // Syringe: down = next potion, up = previous; N = inject.
        sendSelect(KeyBinds.SYRINGE_DOWN, 1);
        sendSelect(KeyBinds.SYRINGE_UP, -1);
        sendInject(KeyBinds.SYRINGE_INJECT);

        ClientCharges.tick();
    }

    private static void sendSelect(KeyMapping key, int delta) {
        while (key.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new SyringeSelectPacket(delta));
        }
    }

    private static void sendInject(KeyMapping key) {
        while (key.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new SyringeInjectPacket());
        }
    }

    private static void sendSlot(KeyMapping key, int slot) {
        while (key.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new UseSlotPacket(slot));
        }
    }

    private static void sendAbility(KeyMapping key, Abilities.Type type) {
        while (key.consumeClick()) {
            ModNetwork.CHANNEL.sendToServer(new UseAbilityPacket(type));
        }
    }

    private ClientInput() {}
}
