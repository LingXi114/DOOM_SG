package com.zhuanz.doomsg.network;

import com.zhuanz.doomsg.common.SyringeLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> Server: inject the worn syringe's currently selected potion. */
public class SyringeInjectPacket {

    public SyringeInjectPacket() {}

    public static void encode(SyringeInjectPacket m, FriendlyByteBuf b) {}

    public static SyringeInjectPacket decode(FriendlyByteBuf b) {
        return new SyringeInjectPacket();
    }

    public static void handle(SyringeInjectPacket m, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer player = c.getSender();
            if (player != null) SyringeLogic.inject(player);
        });
        c.setPacketHandled(true);
    }
}
