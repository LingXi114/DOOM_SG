package com.zhuanz.doomsg.network;

import com.zhuanz.doomsg.common.SyringeLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> Server: cycle the worn syringe's selected potion (delta +1 / -1). */
public class SyringeSelectPacket {

    private final int delta;

    public SyringeSelectPacket(int delta) {
        this.delta = delta;
    }

    public static void encode(SyringeSelectPacket m, FriendlyByteBuf b) {
        b.writeVarInt(m.delta);
    }

    public static SyringeSelectPacket decode(FriendlyByteBuf b) {
        return new SyringeSelectPacket(b.readVarInt());
    }

    public static void handle(SyringeSelectPacket m, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer player = c.getSender();
            if (player != null) SyringeLogic.cycleSelected(player, m.delta);
        });
        c.setPacketHandled(true);
    }
}
